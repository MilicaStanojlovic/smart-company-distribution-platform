package main

import (
	"encoding/json"
	"fmt"
	"math/rand"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
)

type TelemetryDTO struct {
	VehicleId        int     `json:"vehicleId"`
	Latitude         float64 `json:"latitude"`
	Longitude        float64 `json:"longitude"`
	Speed            float64 `json:"speed"`
	DistanceTraveled float64 `json:"distanceTraveled"`
	Status           string  `json:"status"`
}

type VehicleSimulator struct {
	VehicleID int
	Route     [][]float64
	Channel   *amqp.Channel
}

func NewVehicleSimulator(id int, route [][]float64, ch *amqp.Channel) *VehicleSimulator {
	return &VehicleSimulator{
		VehicleID: id,
		Route:     route,
		Channel:   ch,
	}
}

func (v *VehicleSimulator) Start() {

	if len(v.Route) == 0 {
		fmt.Printf("[Vehicle %d] Error: Route is empty! Cannot start simulation.\n", v.VehicleID)
		return
	}

	fmt.Printf("[Vehicle %d] Simulation started.\n", v.VehicleID)

	for {

		for i := 0; i < len(v.Route); i++ {
			point := v.Route[i]

			speed := 50.0 + rand.Float64()*40.0

			v.sendTelemetry(point[0], point[1], speed, float64((i+1)*10), "DRIVING")
			v.sendHeartbeat()

			time.Sleep(5 * time.Second)
		}

		fmt.Printf("[Vehicle %d] Route finished. Stopping for maintenance...\n", v.VehicleID)

		lastPoint := v.Route[len(v.Route)-1]

		for k := 0; k < 3; k++ {
			v.sendTelemetry(lastPoint[0], lastPoint[1], 0.0, 0.0, "STOPPED")
			time.Sleep(2 * time.Second)
		}

		fmt.Printf("[Vehicle %d] Restarting route...\n", v.VehicleID)
	}
}

func (v *VehicleSimulator) sendTelemetry(lat, lon, speed, dist float64, status string) {
	data := TelemetryDTO{
		VehicleId:        v.VehicleID,
		Latitude:         lat,
		Longitude:        lon,
		Speed:            speed,
		DistanceTraveled: dist,
		Status:           status,
	}

	jsonData, _ := json.Marshal(data)

	err := v.Channel.Publish(
		"",
		"vehicle.telemetry",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        jsonData,
		},
	)

	if err != nil {
		fmt.Println("Vehicle publish error:", err)
	}
}
func (v *VehicleSimulator) sendHeartbeat() {

	dto := HeartbeatDTO{
		Type:      "vehicle",
		Id:        v.VehicleID,
		Timestamp: time.Now().Unix(),
	}

	jsonData, _ := json.Marshal(dto)

	err := v.Channel.Publish(
		"",
		"heartbeat",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        jsonData,
		},
	)

	if err != nil {
		fmt.Println("Vehicle heartbeat error:", err)
	}
}
