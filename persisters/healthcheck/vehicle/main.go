package main

import (
	"context"
	"encoding/json"
	"fmt"
	"log"
	"os"

	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go/v2"
	"github.com/jackc/pgx/v4/pgxpool"
	amqp "github.com/rabbitmq/amqp091-go"
)

var (
	rabbitMQURL   = fmt.Sprintf("amqp://%s:%s@rabbitmq-smarteurosupply:5672/", os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
	queueName     = "vehicle_healthcheck"
	postgresURL   = fmt.Sprintf("postgres://%s:%s@db-smarteurosupply:5432/%s", os.Getenv("POSTGRES_USER"), os.Getenv("POSTGRES_PASSWORD"), os.Getenv("POSTGRES_DB"))
	influxDBURL   = "http://influxdb-smarteurosupply:8086"
	influxDBToken = os.Getenv("INFLUX_TOKEN")
	org           = os.Getenv("INFLUX_ORG")
	bucket        = os.Getenv("INFLUX_BUCKET")
)

type HealthCheckMessage struct {
	StatusID  int    `json:"vehicle_status_id"`
	Timestamp string `json:"timestamp"`
}

func main() {
	conn, err := amqp.Dial(rabbitMQURL)
	if err != nil {
		log.Fatalf("Failed to connect to RabbitMQ: %v", err)
	}
	defer conn.Close()

	ch, err := conn.Channel()
	if err != nil {
		log.Fatalf("Failed to open a channel: %v", err)
	}
	defer ch.Close()

	q, err := ch.QueueDeclare(queueName, true, false, false, false, nil)
	if err != nil {
		log.Fatalf("Failed to declare a queue: %v", err)
	}

	msgs, err := ch.Consume(q.Name, "", true, false, false, false, nil)
	if err != nil {
		log.Fatalf("Failed to register a consumer: %v", err)
	}

	pgPool, err := pgxpool.Connect(context.Background(), postgresURL)
	if err != nil {
		log.Fatalf("Failed to connect to PostgreSQL: %v", err)
	}

	influxClient := influxdb2.NewClient(influxDBURL, influxDBToken)
	defer influxClient.Close()
	writeAPI := influxClient.WriteAPI(org, bucket)

	fmt.Println("Waiting for messages...")
	for d := range msgs {
		var healthcheckMessage HealthCheckMessage
		err := json.Unmarshal(d.Body, &healthcheckMessage)
		if err != nil {
			log.Printf("Failed to parse health check message: %v", err)
			continue
		}

		vehicleStatusID := healthcheckMessage.StatusID
		timestamp, err := time.Parse(time.RFC3339, healthcheckMessage.Timestamp)
		if err != nil {
			timestamp = time.Now()
		}
		fmt.Printf("Received health check for vehicle with status id: %d\n", vehicleStatusID)

		var isUp bool
		err = pgPool.QueryRow(context.Background(),
			"SELECT is_up FROM vehicle_status WHERE id = $1", vehicleStatusID).Scan(&isUp)
		if err != nil {
			if err.Error() == "no rows in result set" {
				log.Printf("Vehicle status %d not found in database\n", vehicleStatusID)
				continue
			}
			log.Fatalf("Failed to query PostgreSQL: %v", err)
		}

		if !isUp {
			_, err := pgPool.Exec(context.Background(),
				"UPDATE vehicle_status SET is_up = true, last_healthcheck = $1 WHERE id = $2",
				timestamp, vehicleStatusID)
			if err != nil {
				log.Fatalf("Failed to update vehicle status in PostgreSQL: %v", err)
			}
			fmt.Printf("Vehicle %d status updated to UP\n", vehicleStatusID)

			p := influxdb2.NewPoint("vehicle_status",
				map[string]string{"vehicle_status_id": fmt.Sprintf("%d", vehicleStatusID)},
				map[string]interface{}{"status": true},
				timestamp)
			writeAPI.WritePoint(p)
			writeAPI.Flush()
		} else {
			_, err := pgPool.Exec(context.Background(),
				"UPDATE vehicle_status SET last_healthcheck = $1 WHERE id = $2",
				timestamp, vehicleStatusID)
			if err != nil {
				log.Fatalf("Failed to update vehicle status in PostgreSQL: %v", err)
			}
			fmt.Printf("Vehicle %d timestamp updated\n", vehicleStatusID)
		}
	}
}
