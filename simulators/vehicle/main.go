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

type VehicleConfig struct {
	VehicleID  int     `json:"vehicle_id"`
	LocationID int     `json:"location_id"`
	StatusID   int     `json:"status_id"`
	StartLat   float64 `json:"start_lat"`
	StartLon   float64 `json:"start_lon"`
}

type GlobalConfig struct {
	Vehicles []VehicleConfig `json:"vehicles"`
}

type VehicleMessage struct {
	VehicleID         int     `json:"vehicle_id"`
	VehicleLocationID int     `json:"vehicle_location_id"`
	Longitude         float64 `json:"longitude"`
	Latitude          float64 `json:"latitude"`
	Distance          float64 `json:"distance"`
	Timestamp         string  `json:"timestamp"`
}

type HealthCheckMessage struct {
	StatusID  int    `json:"vehicle_status_id"`
	Timestamp string `json:"timestamp"`
}

func main() {
	vID := flag.Int("id", 1, "The ID of the vehicle to simulate")
	flag.Parse()

	data, err := os.ReadFile("config.json")
	if err != nil {
		log.Fatalf("Read error: %v", err)
	}
	var gConfig GlobalConfig
	json.Unmarshal(data, &gConfig)

	var vData *VehicleConfig
	for _, v := range gConfig.Vehicles {
		if v.VehicleID == *vID {
			vData = &v
			break
		}
	}

	if vData == nil {
		log.Fatalf("Vehicle ID %d not found in config", *vID)
	}

	currentLat := vData.StartLat
	currentLon := vData.StartLon
	currentLocID := vData.LocationID
	heading := rand.Float64() * 2 * math.Pi

	conn, ch := setupRabbit()
	defer conn.Close()
	defer ch.Close()

	ticker := time.NewTicker(10 * time.Second)
	healthCheckTicker := time.NewTicker(1 * time.Minute)

	log.Printf("Vehicle %d started at (%.4f, %.4f) starting at LocationID %d",
		vData.VehicleID, currentLat, currentLon, currentLocID)

	go sendHealthChecks(ch, vData.VehicleID, healthCheckTicker)

	for range ticker.C {
		distance := (40.0 + rand.Float64()*70.0) * (10.0 / 60.0)

		heading += (rand.Float64()*10 - 5) * (math.Pi / 180.0)
		latChange := (distance * math.Cos(heading)) / 111.0
		lonChange := (distance * math.Sin(heading)) / (111.0 * math.Cos(currentLat*math.Pi/180.0))

		currentLat += latChange
		currentLon += lonChange

		msg := VehicleMessage{
			VehicleID:         vData.VehicleID,
			VehicleLocationID: currentLocID,
			Longitude:         currentLon,
			Latitude:          currentLat,
			Distance:          distance,
			Timestamp:         time.Now().Format(time.RFC3339),
		}

		sendVehicleData(ch, msg)
	}
}

func sendVehicleData(ch *amqp.Channel, msg VehicleMessage) {
	body, _ := json.Marshal(msg)
	err := ch.Publish(
		"smarteuro_exchange",
		"vehicle.data",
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
		log.Printf("Vehicle %d moved %.2fkm to (%.4f, %.4f)", msg.VehicleID, msg.Distance, msg.Latitude, msg.Longitude)
	}
}

func sendHealthChecks(ch *amqp.Channel, vehicleID int, ticker *time.Ticker) {
	for range ticker.C {
		msg := HealthCheckMessage{
			StatusID:  vehicleID,
			Timestamp: time.Now().Format(time.RFC3339),
		}
		body, _ := json.Marshal(msg)
		err := ch.Publish(
			"smarteuro_exchange",
			"vehicle.healthcheck",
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
			log.Printf("Healthcheck sent for vehicle %d", vehicleID)
		}
	}
}

func setupRabbit() (*amqp.Connection, *amqp.Channel) {
	log.Println(os.Getenv("RABBITMQ_USER"), os.Getenv("RABBITMQ_PASS"))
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
