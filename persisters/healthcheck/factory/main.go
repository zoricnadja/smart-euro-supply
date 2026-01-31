package main

import (
	"context"
	"encoding/json"
	"fmt"
	"log"
	"os"

	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go/v2"
	"github.com/influxdata/influxdb-client-go/v2/api"
	"github.com/jackc/pgx/v4/pgxpool"
	amqp "github.com/rabbitmq/amqp091-go"
)

var (
	rabbitMQURL   = fmt.Sprintf("amqp://%s:%s@rabbitmq-smarteurosupply:5672/", os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
	queueName     = "factory_healthcheck"
	postgresURL   = fmt.Sprintf("postgres://%s:%s@db-smarteurosupply:5432/%s", os.Getenv("POSTGRES_USER"), os.Getenv("POSTGRES_PASSWORD"), os.Getenv("POSTGRES_DB"))
	influxDBURL   = "http://influxdb-smarteurosupply:8086"
	influxDBToken = os.Getenv("INFLUX_TOKEN")
	org           = os.Getenv("INFLUX_ORG")
	bucket        = os.Getenv("INFLUX_BUCKET")
	checkInterval = 20 * time.Minute // Periodic check interval
	timeout       = 20 * time.Minute // Health check timeout
)

type HealthCheckMessage struct {
	FactoryID   int    `json:"factory_id"`
	FactoryName string `json:"factory_name"`
	Status      string `json:"status"`
	Timestamp   string `json:"timestamp"`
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

	// pgConn, err := pgx.Connect(context.Background(), postgresURL)
	// if err != nil {
	// 	log.Fatalf("Failed to connect to PostgreSQL: %v", err)
	// }
	// defer pgConn.Close(context.Background())
	pgPool, err := pgxpool.Connect(context.Background(), postgresURL)
	if err != nil {
		log.Fatalf("Failed to connect to PostgreSQL: %v", err)
	}

	influxClient := influxdb2.NewClient(influxDBURL, influxDBToken)
	defer influxClient.Close()
	writeAPI := influxClient.WriteAPI(org, bucket)

	go startPeriodicCheck(pgPool, writeAPI)

	fmt.Println("Waiting for messages...")
	for d := range msgs {
		var healthcheckMessage HealthCheckMessage
		err := json.Unmarshal(d.Body, &healthcheckMessage)
		if err != nil {
			log.Printf("Failed to parse health check message: %v", err)
			continue
		}

		factoryID := healthcheckMessage.FactoryID
		timestamp, err := time.Parse(time.RFC3339, healthcheckMessage.Timestamp)
		if err != nil {
			timestamp = time.Now()
		}
		fmt.Printf("Received health check for factory: %d\n", factoryID)

		var isUp bool
		err = pgPool.QueryRow(context.Background(),
			"SELECT is_up FROM factory_status WHERE id = $1", factoryID).Scan(&isUp)
		if err != nil {
			if err.Error() == "no rows in result set" {
				log.Printf("Factory %d not found in database\n", factoryID)
				continue
			}
			log.Fatalf("Failed to query PostgreSQL: %v", err)
		}

		if !isUp {
			_, err := pgPool.Exec(context.Background(),
				"UPDATE factory_status SET is_up = true, last_healthcheck = $1 WHERE id = $2",
				timestamp, factoryID)
			if err != nil {
				log.Fatalf("Failed to update factory status in PostgreSQL: %v", err)
			}
			fmt.Printf("Factory %d status updated to UP\n", factoryID)

			p := influxdb2.NewPoint("factory_status",
				map[string]string{"factory_id": fmt.Sprintf("%d", factoryID)},
				map[string]interface{}{"status": true},
				timestamp)
			writeAPI.WritePoint(p)
			writeAPI.Flush()
		} else {
			_, err := pgPool.Exec(context.Background(),
				"UPDATE factory_status SET last_healthcheck = $1 WHERE id = $2",
				timestamp, factoryID)
			if err != nil {
				log.Fatalf("Failed to update factory status in PostgreSQL: %v", err)
			}
			fmt.Printf("Factory %d timestamp updated\n", factoryID)
		}
	}
}

// func startPeriodicCheck(pgConn *pgx.Conn, writeAPI api.WriteAPI) {
func startPeriodicCheck(pgPool *pgxpool.Pool, writeAPI api.WriteAPI) {
	ticker := time.NewTicker(checkInterval)
	defer ticker.Stop()

	for range ticker.C {
		fmt.Println("Performing periodic check for inactive factories...")

		rows, err := pgPool.Query(context.Background(),
			"SELECT id, is_up FROM factory_status WHERE (last_healthcheck IS NULL OR last_healthcheck < $1) AND is_up = true",
			time.Now().Add(-timeout))
		if err != nil {
			log.Printf("Failed to query PostgreSQL for inactive factories: %v", err)
			continue
		}
		defer rows.Close()

		for rows.Next() {
			var factoryID int
			var isUp bool
			err := rows.Scan(&factoryID, &isUp)
			if err != nil {
				log.Printf("Failed to scan row: %v", err)
				continue
			}

			_, err = pgPool.Exec(context.Background(),
				"UPDATE factory_status SET is_up = false, last_healthcheck = $1 WHERE id = $2",
				time.Now(), factoryID)
			if err != nil {
				log.Printf("Failed to update factory status in PostgreSQL: %v", err)
				continue
			}

			p := influxdb2.NewPoint("factory_status",
				map[string]string{"factory_id": fmt.Sprintf("%d", factoryID)},
				map[string]interface{}{"status": false},
				time.Now())
			writeAPI.WritePoint(p)
			writeAPI.Flush()

			fmt.Printf("Factory %d status updated to DOWN\n", factoryID)
		}
	}
}
