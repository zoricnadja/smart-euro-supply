package main

import (
	"context"
	"database/sql"
	"encoding/json"
	"fmt"
	"log"
	"os"
	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go"
	_ "github.com/jackc/pgx/v5/stdlib"
	amqp "github.com/rabbitmq/amqp091-go"
	"github.com/redis/go-redis/v9"
)

type FactoryMessage struct {
	FactoryID int    `json:"factory_id"`
	ProductID int    `json:"product_id"`
	Quantity  int    `json:"quantity"`
	Timestamp string `json:"timestamp"`
}

func main() {
	pgConn := fmt.Sprintf(
		"postgres://%s:%s@db-smarteurosupply:5432/%s",
		os.Getenv("POSTGRES_USER"),
		os.Getenv("POSTGRES_PASSWORD"),
		os.Getenv("POSTGRES_DB"),
	)
	db, err := sql.Open("pgx", pgConn)
	if err != nil {
		log.Fatal(err)
	}
	defer func(db *sql.DB) {
		err := db.Close()
		if err != nil {
			log.Fatal(err)
		}
	}(db)

	// options := influxdb2.DefaultOptions().
	// 	SetBatchSize(1000).
	// 	SetFlushInterval(5000)

	// influxClient := influxdb2.NewClientWithOptions(
	// 	os.Getenv("INFLUX_URL"),
	// 	os.Getenv("INFLUX_TOKEN"),
	// 	options,
	// )
	influxClient := influxdb2.NewClient(
		os.Getenv("INFLUX_URL"),
		os.Getenv("INFLUX_TOKEN"),
	)
	defer influxClient.Close()

	writeAPI := influxClient.WriteAPI(
		os.Getenv("INFLUX_ORG"),
		os.Getenv("INFLUX_BUCKET"),
	)
	defer writeAPI.Flush()

	go func() {
		for err := range writeAPI.Errors() {
			log.Println("Influx async write error:", err)
		}
	}()

	redisClient := redis.NewClient(&redis.Options{
		Addr:     os.Getenv("REDIS_ADDR"),
		Password: os.Getenv("REDIS_PASSWORD"),
		DB:       0,
	})
	defer redisClient.Close()

	ctx := context.Background()
	if err := redisClient.Ping(ctx).Err(); err != nil {
		log.Fatal("Redis connection failed:", err)
	}
	log.Println("Redis connected successfully")

	rmqURL := fmt.Sprintf(
		"amqp://%s:%s@rabbitmq-smarteurosupply:5672/",
		os.Getenv("RABBITMQ_USER"),
		os.Getenv("RABBITMQ_PASS"),
	)

	conn, err := amqp.Dial(rmqURL)
	if err != nil {
		log.Fatal(err)
	}
	defer func(conn *amqp.Connection) {
		err := conn.Close()
		if err != nil {
			log.Fatal(err)
		}
	}(conn)

	ch, err := conn.Channel()
	if err != nil {
		log.Fatal(err)
	}
	defer ch.Close()

	msgs, err := ch.Consume("factories", "", true, false, false, false, nil)
	if err != nil {
		log.Fatal(err)
	}

	log.Println("Factory Persister started...")

	for d := range msgs {
		var msg FactoryMessage
		if err := json.Unmarshal(d.Body, &msg); err != nil {
			log.Println("Invalid message format:", err)
			continue
		}

		t, err := time.Parse(time.RFC3339, msg.Timestamp)
		if err != nil {
			t = time.Now()
		}

		tx, err := db.Begin()
		if err != nil {
			log.Println(fmt.Errorf("failed to begin transaction: %w", err))
			continue
		}

		_, err = tx.Exec(`SELECT id FROM products WHERE id = $1 FOR UPDATE`, msg.ProductID)
		if err != nil {
			tx.Rollback()
			log.Println(fmt.Errorf("failed to lock product row: %w", err))
			continue
		}

		_, err = db.Exec(`UPDATE quantity SET value = value + $1 WHERE id = $2`, msg.Quantity, msg.ProductID)
		if err != nil {
			tx.Rollback()
			log.Println("Postgres error:", err)
			continue
		}

		if err := tx.Commit(); err != nil {
			log.Println(fmt.Errorf("failed to commit transaction: %w", err))
			continue
		}

		p := influxdb2.NewPoint(
			"factory_stats",
			map[string]string{
				"factory_id": fmt.Sprintf("%d", msg.FactoryID),
				"product_id": fmt.Sprintf("%d", msg.ProductID),
			},
			map[string]interface{}{
				"quantity": msg.Quantity,
			},
			t,
		)
		writeAPI.WritePoint(p)

		if err := invalidateProductCache(ctx, redisClient, msg.ProductID); err != nil {
			log.Println("Cache invalidation error:", err)
		}

		log.Printf("Persisted: Product %d, Quantity %d", msg.ProductID, msg.Quantity)
	}
}

func invalidateProductCache(ctx context.Context, client *redis.Client, productID int) error {
	pattern := fmt.Sprintf("products::%d:*", productID)
	var cursor uint64

	for {
		keys, nextCursor, err := client.Scan(ctx, cursor, pattern, 100).Result()
		if err != nil {
			return err
		}

		if len(keys) > 0 {
			if _, err := client.Del(ctx, keys...).Result(); err != nil {
				return err
			}
		}

		cursor = nextCursor
		if cursor == 0 {
			break
		}
	}
	return nil
}
