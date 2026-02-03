package main

import (
	"encoding/json"
	"fmt"
	"log"
	"math"
	"math/rand"
	"os"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
)

type SectorConfig struct {
	SectorID         int     `json:"sector_id"`
	TemperatureID    int     `json:"temperature_id"`
	StartTemperature float64 `json:"start_temperature"`
	StatusID         int     `json:"status_id"`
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
	data, err := os.ReadFile("config.json")
	if err != nil {
		log.Fatalf("Read error: %v", err)
	}
	var gConfig GlobalConfig
	if err := json.Unmarshal(data, &gConfig); err != nil {
		log.Fatalf("Error parsing JSON: %v", err)
	}

	conn, ch := setupRabbit()
	defer func(conn *amqp.Connection) {
		err := conn.Close()
		if err != nil {
			log.Fatal(err)
		}
	}(conn)
	defer func(ch *amqp.Channel) {
		err := ch.Close()
		if err != nil {
			log.Fatal(err)
		}
	}(ch)

	log.Printf("Simulator started. Number of sectors: %d", len(gConfig.Sectors))

	for _, sector := range gConfig.Sectors {
		go simulateSector(ch, sector)
	}

	select {}
}

func simulateSector(ch *amqp.Channel, sData SectorConfig) {

	initialDelay := time.Duration(rand.Intn(60)) * time.Second
	time.Sleep(initialDelay)

	currentTemp := sData.StartTemperature
	currentTempID := sData.TemperatureID

	dataTicker := time.NewTicker(10 * time.Minute)
	healthTicker := time.NewTicker(1 * time.Minute)

	defer dataTicker.Stop()
	defer healthTicker.Stop()

	log.Printf("[Sektor %d] Simulation active (Start Temp: %.2f°C)", sData.SectorID, currentTemp)

	go func() {
		for range healthTicker.C {
			sendHealthCheck(ch, sData.StatusID)
		}
	}()

	for range dataTicker.C {
		timeOfDay := math.Mod(float64(time.Now().Unix()), 86400) / 86400  // 0-1 over 24 hours
		seasonalTemp := 15 + 10*math.Sin(2*math.Pi*timeOfDay)             // ±10°C variation
		randomDrift := (rand.Float64() - 0.5) * 2                         // ±1°C random drift
		temperatureChange := (seasonalTemp-currentTemp)*0.1 + randomDrift // Gradual convergence

		currentTemp += temperatureChange

		msg := SectorMessage{
			SectorID:      sData.SectorID,
			TemperatureID: currentTempID,
			Temperature:   currentTemp,
			Timestamp:     time.Now().Format(time.RFC3339),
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
		log.Printf("[DATA] Sector %d -> %.2f°C", msg.SectorID, msg.Temperature)
	}
}

func sendHealthCheck(ch *amqp.Channel, statusID int) {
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

func setupRabbit() (*amqp.Connection, *amqp.Channel) {
	user := os.Getenv("RABBITMQ_USER")
	pass := os.Getenv("RABBITMQ_PASS")
	if user == "" {
		user = "guest"
	}
	if pass == "" {
		pass = "guest"
	}

	rmqURL := fmt.Sprintf("amqp://%s:%s@localhost:5672/", user, pass)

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
