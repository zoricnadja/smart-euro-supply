package main

import (
	"context"
	"database/sql"
	"encoding/json"
	"fmt"
	"log"
	"os"
	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go/v2"
	_ "github.com/jackc/pgx/v5/stdlib"
	amqp "github.com/rabbitmq/amqp091-go"
)

type VehicleMessage struct {
	VehicleID         int     `json:"vehicle_id"`
	VehicleLocationID int     `json:"vehicle_location_id"`
	Longitude         float64 `json:"longitude"`
	Latitude          float64 `json:"latitude"`
	Distance          float64 `json:"distance"`
	Timestamp         string  `json:"timestamp"`
}

func main() {
	// 1. Database Connections
	pgConn := fmt.Sprintf("postgres://%s:%s@db-smarteurosupply:5432/%s",
		os.Getenv("POSTGRES_USER"), os.Getenv("POSTGRES_PASSWORD"), os.Getenv("POSTGRES_DB"))
	db, _ := sql.Open("pgx", pgConn)

	influxClient := influxdb2.NewClient(os.Getenv("INFLUX_URL"), os.Getenv("INFLUX_TOKEN"))
	writeAPI := influxClient.WriteAPIBlocking(os.Getenv("INFLUX_ORG"), os.Getenv("INFLUX_BUCKET"))

	// 2. RabbitMQ Connection
	rmqURL := fmt.Sprintf("amqp://%s:%s@rabbitmq-smarteurosupply:5672/",
		os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
	conn, _ := amqp.Dial(rmqURL)
	ch, _ := conn.Channel()

	msgs, _ := ch.Consume("vehicles", "", true, false, false, false, nil)

	log.Println("Vehicle Persister [Bucket: " + os.Getenv("INFLUX_BUCKET") + "] started...")

	for d := range msgs {
		var msg VehicleMessage
		if err := json.Unmarshal(d.Body, &msg); err != nil {
			continue
		}

		// Parse the simulator timestamp
		t, err := time.Parse(time.RFC3339, msg.Timestamp)
		if err != nil {
			t = time.Now() // Fallback
		}

		db.Exec(`UPDATE vehicle_location SET longitude = $1, latitude = $2 WHERE id = $3`,
			msg.Longitude, msg.Latitude, msg.VehicleLocationID)

		p := influxdb2.NewPoint(
			"location_stats",
			map[string]string{"vehicle_id": fmt.Sprintf("%d", msg.VehicleID)},
			map[string]interface{}{"distance": msg.Distance},
			t,
		)
		writeAPI.WritePoint(context.Background(), p)

		log.Printf("Persisted vehicle_id=%d location_id=%d distance=%.2f\n",
			msg.VehicleID, msg.VehicleLocationID, msg.Distance)
	}
}
