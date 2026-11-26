package main

import (
	"encoding/json"
	"fmt"
	"math/rand"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
)

type FactoryProductionDTO struct {
	FactoryId          int         `json:"factoryId"`
	ProducedQuantities map[int]int `json:"producedQuantities"`
	Status             string      `json:"status"`
	Timestamp          int64       `json:"timestamp"`
}

type FactoryProductConfig struct {
	ProductId   int
	MinQuantity int
	MaxQuantity int
}

type FactorySimulator struct {
	FactoryId int
	Products  []FactoryProductConfig
	Channel   *amqp.Channel
}

func NewFactorySimulator(factoryId int, products []FactoryProductConfig, ch *amqp.Channel) *FactorySimulator {
	return &FactorySimulator{
		FactoryId: factoryId,
		Products:  products,
		Channel:   ch,
	}
}

func (f *FactorySimulator) Start() {
	if len(f.Products) == 0 {
		fmt.Printf("[Factory %d] Error: no products configured!\n", f.FactoryId)
		return
	}

	fmt.Printf("[Factory %d] Simulator started. Targeted times: 00:00 and 12:00\n", f.FactoryId)

	// heartbeat
	go func() {
		ticker := time.NewTicker(30 * time.Second)
		for range ticker.C {
			f.sendHeartbeat()
		}
	}()

	// production
	for {
		now := time.Now()
		nextRun := f.calculateNextRun(now)
		sleepDuration := time.Until(nextRun)

		fmt.Printf("[Factory %d] Waiting %v until next production report (%s)...\n",
			f.FactoryId, sleepDuration.Truncate(time.Second), nextRun.Format("15:04"))

		time.Sleep(sleepDuration)
		f.simulateProduction()

		time.Sleep(1 * time.Second)
	}
}

func (f *FactorySimulator) calculateNextRun(now time.Time) time.Time {
	noon := time.Date(now.Year(), now.Month(), now.Day(), 12, 0, 0, 0, now.Location())
	midnight := time.Date(now.Year(), now.Month(), now.Day()+1, 0, 0, 0, 0, now.Location())

	if now.Before(noon) {
		return noon
	}
	return midnight
}

func (f *FactorySimulator) simulateProduction() {
	production := make(map[int]int)
	hour := time.Now().Hour()

	// lower production rate for night shifts
	shiftFactor := 1.0
	if hour == 0 {
		shiftFactor = 0.85
	}

	for _, p := range f.Products {
		// average product quantity
		mean := float64(p.MinQuantity+p.MaxQuantity) / 2.0
		stdDev := mean * 0.1 // 10% variation

		// generate random amount close to the average
		val := (rand.NormFloat64()*stdDev + mean) * shiftFactor

		// keeping the result within allowed min/max limits
		quantity := int(val)
		if quantity < p.MinQuantity {
			quantity = p.MinQuantity
		}
		if quantity > p.MaxQuantity {
			quantity = p.MaxQuantity
		}

		production[p.ProductId] = quantity
	}

	dto := FactoryProductionDTO{
		FactoryId:          f.FactoryId,
		ProducedQuantities: production,
		Status:             "ONLINE",
		Timestamp:          time.Now().Unix(),
	}

	f.publish("factory.production", dto)
	fmt.Printf("[Factory %d] Production report sent at %s\n", f.FactoryId, time.Now().Format("15:04:05"))
}

func (f *FactorySimulator) sendHeartbeat() {
	dto := HeartbeatDTO{
		Type:      "factory",
		Id:        f.FactoryId,
		Timestamp: time.Now().Unix(),
	}
	f.publish("heartbeat", dto)
}

func (f *FactorySimulator) publish(routingKey string, payload interface{}) {
	jsonData, _ := json.Marshal(payload)
	_ = f.Channel.Publish(
		"",
		routingKey,
		false,
		false,
		amqp.Publishing{
			ContentType: "application/json",
			Body:        jsonData,
		},
	)
}
