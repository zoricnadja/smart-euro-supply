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
	SectorID         int     `json:"sector_id"`
	TemperatureID    int     `json:"temperature_id"`
	StartTemperature float64 `json:"start_temperature"`
	StatusID         int     `json:"status_id"`
}

type WarehouseConfig struct {
	WarehouseID int            `json:"warehouse_id"`
	Sectors     []SectorConfig `json:"sectors"`
}

type GlobalConfig struct {
	Warehouses []WarehouseConfig `json:"warehouses"`
}

type SectorMessage struct {
	WarehouseID   int     `json:"warehouse_id"`
	SectorID      int     `json:"sector_id"`
	TemperatureID int     `json:"temperature_id"`
	Temperature   float64 `json:"temperature"`
	Timestamp     string  `json:"timestamp"`
}

type HealthCheckMessage struct {
	StatusID  int    `json:"sector_status_id"`
	Timestamp string `json:"timestamp"`
}

func main() {
	wID := flag.Int("warehouse", 1, "simulated warehouse id")
	flag.Parse()

	data, err := os.ReadFile("config.json")
	if err != nil {
		log.Fatalf("Read error: %v", err)
	}
	var gConfig GlobalConfig
	if err := json.Unmarshal(data, &gConfig); err != nil {
		log.Fatalf("Error parsing JSON: %v", err)
	}

	var currentWarehouse *WarehouseConfig
	for _, w := range gConfig.Warehouses {
		if w.WarehouseID == *wID {
			currentWarehouse = &w
			break
		}
	}

	if currentWarehouse == nil {
		log.Fatalf("Warehouse with id %d is  not found in config!", *wID)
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

	log.Printf("Instance started: Warehouse %d with %d sectors", currentWarehouse.WarehouseID, len(currentWarehouse.Sectors))

	for _, sector := range currentWarehouse.Sectors {
		go simulateSector(ch, currentWarehouse.WarehouseID, sector)
	}

	select {}
}

func simulateSector(ch *amqp.Channel, wID int, sData SectorConfig) {
	time.Sleep(time.Duration(rand.Intn(30)) * time.Second)

	currentTemp := sData.StartTemperature
	dataTicker := time.NewTicker(10 * time.Minute)
	healthTicker := time.NewTicker(1 * time.Minute)

	defer dataTicker.Stop()
	defer healthTicker.Stop()

	log.Printf("[Sektor %d] Simulation active (Start Temp: %.2f°C)", sData.SectorID, currentTemp)

	go func() {
		for range healthTicker.C {
			sendHealthCheck(ch, wID, sData.StatusID)
		}
	}()

	for range dataTicker.C {
		timeOfDay := math.Mod(float64(time.Now().Unix()), 86400) / 86400
		seasonalTemp := 15 + 10*math.Sin(2*math.Pi*timeOfDay)
		randomDrift := (rand.Float64() - 0.5) * 2
		temperatureChange := (seasonalTemp-currentTemp)*0.1 + randomDrift

		currentTemp += temperatureChange

		msg := SectorMessage{
			SectorID:      sData.SectorID,
			TemperatureID: sData.TemperatureID,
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
		log.Printf("[W:%d] Failed to send data: %v", msg.WarehouseID, err)
	} else {
		log.Printf("[DATA][W:%d] Sector %d -> %.2f°C", msg.WarehouseID, msg.SectorID, msg.Temperature)
	}
}

func sendHealthCheck(ch *amqp.Channel, wID int, statusID int) {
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
		log.Printf("[W:%d] Failed healthcheck: %v", wID, err)
	}
}

func setupRabbit() (*amqp.Connection, *amqp.Channel) {
	user, pass := os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS")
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
