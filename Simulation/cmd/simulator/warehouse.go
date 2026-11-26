package main

import (
	"encoding/json"
	"fmt"
	amqp "github.com/rabbitmq/amqp091-go"
	"math"
	"math/rand"
	"time"
)

type WarehouseSectorTelemetryDTO struct {
	WarehouseId int     `json:"warehouseId"`
	SectorId    int     `json:"sectorId"`
	SectorName  string  `json:"sectorName"`
	Temperature float64 `json:"temperature"`
	Status      string  `json:"status"` // "ONLINE" (ili "OK")
}

type WarehouseSectorConfig struct {
	SectorId    int     `json:"id"`
	SectorName  string  `json:"name"`
	TargetTemp  float64 `json:"target_temp"` // Usklađeno sa tvojim JSON-om
	CurrentTemp float64 `json:"-"`
}

type WarehouseSimulator struct {
	WarehouseID int
	Sectors     []WarehouseSectorConfig
	Channel     *amqp.Channel
	Interval    time.Duration
}

type HeartbeatDTO struct {
	Type      string `json:"type"`
	Id        int    `json:"id"`
	Timestamp int64  `json:"timestamp"`
}

// Struktura koja prati JSON (dodaj je u main.go ili simulator.go)
type WarehouseConfig struct {
	WarehouseID int                     `json:"warehouse_id"`
	Name        string                  `json:"name"`
	Sectors     []WarehouseSectorConfig `json:"sectors"`
}

func NewWarehouseSimulator(warehouseID int, sectors []WarehouseSectorConfig, ch *amqp.Channel) *WarehouseSimulator {
	return &WarehouseSimulator{
		WarehouseID: warehouseID,
		Sectors:     sectors,
		Channel:     ch,
		Interval:    10 * time.Minute,
	}
}

func (w *WarehouseSimulator) Start() {
	if len(w.Sectors) == 0 {
		fmt.Printf("[Warehouse %d] Error: no sectors configured.\n", w.WarehouseID)
		return
	}

	fmt.Printf("[Warehouse %d] Simulation started. Sectors=%d Interval=%s\n", w.WarehouseID, len(w.Sectors), w.Interval)

	ticker := time.NewTicker(w.Interval)
	defer ticker.Stop()

	// Pošalji odmah na startu
	w.sendAllSectorsOnce()
	w.sendHeartbeat()

	for range ticker.C {
		w.sendAllSectorsOnce()
		w.sendHeartbeat()
	}
}
func (w *WarehouseSimulator) sendAllSectorsOnce() {
	for _, s := range w.Sectors {
		temp := randomInRange(10, 28)

		dto := WarehouseSectorTelemetryDTO{
			WarehouseId: w.WarehouseID,
			SectorId:    s.SectorId,
			SectorName:  s.SectorName,
			Temperature: temp,
			Status:      "ONLINE",
		}

		w.post(dto)
	}
}

func (w *WarehouseSimulator) sendAllSectorsOnce2() {
	for i := range w.Sectors {
		s := &w.Sectors[i]

		// Inicijalizacija na ciljnu temperaturu
		if s.CurrentTemp == 0 {
			s.CurrentTemp = s.TargetTemp
		}

		// Promena za max +/- 0.15 stepeni
		change := (rand.Float64() * 0.3) - 0.15
		s.CurrentTemp += change

		// Mehanizam "vraćanja" ka ciljnoj temperaturi (da ne ode u beskonačno)
		// Ako je pretoplo, veća je šansa da sledeća promena bude hlađenje
		if s.CurrentTemp > s.TargetTemp+2 {
			s.CurrentTemp -= 0.1
		} else if s.CurrentTemp < s.TargetTemp-2 {
			s.CurrentTemp += 0.1
		}
		dto := WarehouseSectorTelemetryDTO{
			WarehouseId: w.WarehouseID,
			SectorId:    s.SectorId,
			SectorName:  s.SectorName,
			Temperature: math.Round(s.CurrentTemp*100) / 100, // Zaokruživanje
			Status:      "ONLINE",
		}

		w.post(dto)

	}
}

func (w *WarehouseSimulator) post(dto WarehouseSectorTelemetryDTO) {
	jsonData, err := json.Marshal(dto)
	if err != nil {
		fmt.Printf("[Warehouse %d] Marshal error: %v\n", w.WarehouseID, err)
		return
	}

	err = w.Channel.Publish(
		"",
		"warehouse.telemetry",
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        jsonData,
		},
	)

	if err != nil {
		fmt.Printf("[Warehouse %d] RabbitMQ  error: %v\n", w.WarehouseID, err)
		return
	}
}

func randomInRange(min, max float64) float64 {
	if max < min {
		min, max = max, min
	}
	value := min + rand.Float64()*(max-min)

	// zaokruzivanje na 2 decimale
	return math.Round(value*100) / 100

}
func (w *WarehouseSimulator) sendHeartbeat() {

	dto := HeartbeatDTO{
		Type:      "warehouse",
		Id:        w.WarehouseID,
		Timestamp: time.Now().Unix(),
	}

	jsonData, _ := json.Marshal(dto)

	err := w.Channel.Publish(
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
		fmt.Println("Heartbeat error:", err)
	}
}
