package main

import (
	"encoding/json"
	// "flag"
	"fmt"
	"log"
	"math/rand"
	"os"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
)

type Product struct {
	ID            int  `json:"product_id"`
	MinProduction *int `json:"min_production"`
	MaxProduction *int `json:"max_production"`
}

type Factory struct {
	ID       int       `json:"factory_id"`
	Products []Product `json:"products"`
}

type Config struct {
	Factories []Factory `json:"factories"`
}

type FactoryMessage struct {
	FactoryID int    `json:"factory_id"`
	ProductID int    `json:"product_id"`
	Quantity  int    `json:"quantity"`
	Timestamp string `json:"timestamp"`
}

type HealthCheckMessage struct {
	FactoryID int    `json:"factory_id"`
	Status    string `json:"status"`
	Timestamp string `json:"timestamp"`
}

func loadConfig(filename string) (*Config, error) {
	data, err := os.ReadFile(filename)
	if err != nil {
		return nil, err
	}
	var config Config
	err = json.Unmarshal(data, &config)
	if err != nil {
		return nil, err
	}
	return &config, nil
}

func generateProduction(product Product) int {
	return rand.Intn(*product.MaxProduction-*product.MinProduction+1) + *product.MinProduction
}

func sendToRabbitMQ(ch *amqp.Channel, message FactoryMessage) error {
	body, err := json.Marshal(message)
	if err != nil {
		return err
	}

	err = ch.Publish(
		"smarteuro_exchange",
		"factory.data",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        body,
		},
	)
	return err
}

func sendHealthCheck(ch *amqp.Channel, factory Factory, status string) {
	message := HealthCheckMessage{
		FactoryID: factory.ID,
		Status:    status,
		Timestamp: time.Now().Format(time.RFC3339),
	}
	body, err := json.Marshal(message)
	if err != nil {
		log.Printf("Failed to serialize health check message: %v", err)
		return
	}

	err = ch.Publish(
		"smarteuro_exchange",
		"factory.healthcheck",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        body,
		},
	)
	if err != nil {
		log.Printf("Failed to send health check message: %v", err)
	} else {
		log.Printf("Sent health check: %s", body)
	}
}

func main() {
	// factoryID := flag.Int("id", 1, "Factory ID to simulate")
	// flag.Parse()

	config, err := loadConfig("config.json")
	if err != nil {
		log.Fatalf("Failed to load config: %v", err)
	}

	// var selectedFactory *Factory
	// for _, factory := range config.Factories {
	// 	if factory.ID == *factoryID {
	// 		selectedFactory = &factory
	// 		break
	// 	}
	// }
	// if selectedFactory == nil {
	// 	log.Fatalf("Factory with ID %d not found", *factoryID)
	// }

	ticker := time.NewTicker(12 * time.Hour)
	defer ticker.Stop()

	healthTicker := time.NewTicker(15 * time.Minute)
	defer healthTicker.Stop()

	rmqURL := fmt.Sprintf("amqp://%s:%s@rabbitmq-smarteurosupply:5672/",
		os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
	conn, err := amqp.Dial(rmqURL)
	if err != nil {
		log.Fatalf("Failed to connect to RabbitMQ: %v", err)
	}
	defer conn.Close()

	ch, err := conn.Channel()
	if err != nil {
		log.Fatalf("Failed to open a channel: %v", err)
	}
	defer ch.Close()

	log.Println("Factory Simulator started...")
	go func() {
		for range ticker.C {
			log.Println("Sending data...")
			for _, factory := range config.Factories {
				// for _, product := range selectedFactory.Products {}
				for _, product := range factory.Products {
					quantity := generateProduction(product)
					message := FactoryMessage{
						FactoryID: factory.ID,
						ProductID: product.ID,
						Quantity:  quantity,
						Timestamp: time.Now().Format(time.RFC3339),
					}
					err := sendToRabbitMQ(ch, message)
					if err != nil {
						log.Printf("Failed to send message: %v", err)
					} else {
						messageJSON, _ := json.Marshal(message)
						log.Printf("Sent message: %s", messageJSON)
					}
				}
			}
		}
	}()

	for range healthTicker.C {
		log.Println("Sending health checks...")
		for _, factory := range config.Factories {
			// 10% chance for a factory to be down
			if rand.Intn(100) < 10 {
				log.Printf("Factory with ID %d is down", factory.ID)
				// sendHealthCheck(ch, factory, "down")
			} else {
				// sendHealthCheck(ch, *selectedFactory, "up")
				sendHealthCheck(ch, factory, "up")
			}
		}
	}
}
