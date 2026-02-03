package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"log"
	"math"
	"math/rand"
	"os"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
)

type SectorConfig struct {
	SectorID           int     `json:"sector_id"`
	TemperatureID      int     `json:"temperature_id"`
	StartTemperature   float64 `json:"start_temperature"`
	StatusID           int     `json:"status_id"`
}

type SectorMessage struct {
	SectorID      int     `json:"sector_id"`
	TemperatureID int     `json:"temperature_id"`
	Temperature   float64 `json:"temperature"`
	Timestamp     string  `json:"timestamp"`
}

type GlobalConfig struct {
	Sectors []SectorConfig `json:"sectors"`
}

type HealthCheckMessage struct {
	StatusID  int    `json:"sector_status_id"`
	Timestamp string `json:"timestamp"`
}

func main() {
	sID := flag.Int("id", 1, "The ID of the sector to simulate")
	flag.Parse()

	data, err := os.ReadFile("config.json")
	if err != nil {
		log.Fatalf("Read error: %v", err)
	}
	var gConfig GlobalConfig
	json.Unmarshal(data, &gConfig)

	var sData *SectorConfig
	for _, s := range gConfig.Sectors {
		if s.SectorID == *sID {
			sData = &s
			break
		}
	}

	if sData == nil {
		log.Fatalf("Sector ID %d not found in config", *sID)
	}

	currentTemp := sData.StartTemperature
	currentTempID := sData.TemperatureID
	heading := rand.Float64() * 2 * math.Pi

	conn, ch := setupRabbit()
	defer conn.Close()
	defer ch.Close()

	ticker := time.NewTicker(10 * time.Minute)
	healthCheckTicker := time.NewTicker(1 * time.Minute)

	log.Printf("Sector %d started at (%.4f, %.4f) starting at TemperatureID %d",
		sData.SectorID, currentTemp, currentTempID)

	go sendHealthChecks(ch, sData.StatusID, healthCheckTicker)

	for range ticker.C {
		timeOfDay := math.Mod(float64(time.Now().Unix()), 86400) / 86400 // 0-1 over 24 hours
		seasonalTemp := 15 + 10*math.Sin(2*math.Pi*timeOfDay) // ±10°C variation
		randomDrift := (rand.Float64() - 0.5) * 2 // ±1°C random drift
		temperatureChange := (seasonalTemp - currentTemp) * 0.1 + randomDrift // Gradual convergence

		currentTemp += temperatureChange

		msg := SectorMessage{
			SectorID:         sData.SectorID,
			TemperatureID:    currentTempID,
			Temperature:      currentTemp,
			Timestamp:        time.Now().Format(time.RFC3339),
		}

		sendSectorData(ch, msg)
	}
}

func sendSectorData(ch *amqp.Channel, msg SectorMessage) {
	body, _ := json.Marshal(msg)
	err := ch.Publish(
		"smarteuro_exchange",
		"sector.data",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        body,
		},
	)
	if err != nil {
		log.Printf("Failed to send: %v", err)
	} else {
		log.Printf("Sector %d changed temperature to %.2f°C at timestamp %s", msg.SectorID, msg.Temperature, msg.Timestamp)
	}
}

func sendHealthChecks(ch *amqp.Channel, statusID int, ticker *time.Ticker) {
	for range ticker.C {
		msg := HealthCheckMessage{
			StatusID:  statusID,
			Timestamp: time.Now().Format(time.RFC3339),
		}
		body, _ := json.Marshal(msg)
		err := ch.Publish(
			"smarteuro_exchange",
			"sector.healthcheck",
			false,
			false,
			amqp.Publishing{
				ContentType: "application/json",
				Body:        body,
			},
		)
		if err != nil {
			log.Printf("Failed to send healthcheck: %v", err)
		} else {
			log.Printf("Healthcheck sent for sector with status %d", statusID)
		}
	}
}

func setupRabbit() (*amqp.Connection, *amqp.Channel) {
	rmqURL := fmt.Sprintf("amqp://%s:%s@localhost:5672/",
		os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
	conn, err := amqp.Dial(rmqURL)
	if err != nil {
		log.Fatalf("Conn error: %v", err)
	}
	ch, err := conn.Channel()
	if err != nil {
		log.Fatalf("Channel error: %v", err)
	}
	return conn, ch
}
