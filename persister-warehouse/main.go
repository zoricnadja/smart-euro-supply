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

type SectorMessage struct {
	SectorID      int     `json:"sector_id"`
	TemperatureID int     `json:"temperature_id"`
	Temperature   float64 `json:"temperature"`
	Timestamp     string  `json:"timestamp"`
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
	conn, err := amqp.Dial(rmqURL)
	if err != nil {
		log.Fatal(err)
	}
	ch, _ := conn.Channel()

	msgs, err := ch.Consume("warehouses", "", true, false, false, false, nil)
	if err != nil {
		log.Fatal(err)
	}
	log.Println("Sector Persister [Bucket: " + os.Getenv("INFLUX_BUCKET") + "] started...")

	for d := range msgs {
		var msg SectorMessage
		if err := json.Unmarshal(d.Body, &msg); err != nil {
			continue
		}

		// Parse the simulator timestamp
		t, err := time.Parse(time.RFC3339, msg.Timestamp)
		if err != nil {
			t = time.Now() // Fallback
		}

		_, err = db.Exec(`UPDATE temperature SET value = $1 WHERE id = $2`,
			msg.Temperature, msg.TemperatureID)
		if err != nil {
			log.Fatal(err)
		}

		p := influxdb2.NewPoint(
			"temperature_stats",
			map[string]string{"sector_id": fmt.Sprintf("%d", msg.SectorID)},
			map[string]interface{}{"temperature": msg.Temperature},
			t,
		)
		err = writeAPI.WritePoint(context.Background(), p)
		if err != nil {
			log.Println("Error occurred while writing a point : ", err.Error())
		}

		log.Printf("Persisted sector_id=%d temperature_id=%d temperature=%.2f\n",
			msg.SectorID, msg.TemperatureID, msg.Temperature)
	}
}
