package main

import (
	"encoding/json"
	"flag"
	"fmt"
	"log"
	"math/rand"
	"os"
	"time"
)

type FactoryConfigFile struct {
	Factories []FactoryEntry `json:"factories"`
}

type FactoryEntry struct {
	Id       int                    `json:"id"`
	Products []FactoryProductConfig `json:"products"`
}

func loadConfig(path string) FactoryConfigFile {
	file, err := os.ReadFile(path)
	if err != nil {
		log.Fatalf("Error reading config file: %s", err)
	}
	var config FactoryConfigFile
	if err := json.Unmarshal(file, &config); err != nil {
		log.Fatalf("Error parsing config file: %s", err)
	}
	return config
}
func LoadWarehouseConfig(filename string) []WarehouseConfig {
	file, err := os.ReadFile(filename)
	if err != nil {
		panic("Fajl sa konfiguracijom magacina nije pronađen!")
	}

	var config []WarehouseConfig
	json.Unmarshal(file, &config)
	return config
}

func main() {
	// to prevent each simulator generating the same values
	rand.Seed(time.Now().UnixNano())

	// run with: go run main.go -factory=1
	// the -config flag is optional, it defaults to "config.json" if not specified
	factoryID := flag.Int("factory", 1, "Simulated factory ID")
	configPath := flag.String("config", "config.json", "Config file path")
	flag.Parse()

	conn, ch := ConnectRabbit()
	defer conn.Close()
	defer ch.Close()

	queues := []string{"vehicle.telemetry", "warehouse.telemetry", "factory.production", "heartbeat"}
	for _, q := range queues {
		_, err := ch.QueueDeclare(q, true, false, false, false, nil)
		if err != nil {
			panic(err)
		}
	}

	db := ConnectToDB()
	defer db.Close()

	fmt.Println("🚀 Simulator service started.")

	// ===== WAREHOUSE SIMULATOR =====
	configs := LoadWarehouseConfig("config/warehouses.json")

	// 3. Pokreni po jedan simulator (Goroutine) za svaki magacin iz JSON-a
	for _, cfg := range configs {
		ws := NewWarehouseSimulator(cfg.WarehouseID, cfg.Sectors, ch)

		// Možeš podesiti različite intervale ako želiš, 600-10min
		ws.Interval = 10 * time.Second

		go ws.Start() // Ovo pokreće simulator u pozadini
		fmt.Printf("✅ Started simulator for: %s (ID: %d)\n", cfg.Name, cfg.WarehouseID)
	}

	// **********  FACTORY SIMULATOR  **********
	fullFactoryConfig := loadConfig(*configPath)
	var myProducts []FactoryProductConfig
	found := false

	for _, f := range fullFactoryConfig.Factories {
		if f.Id == *factoryID {
			myProducts = f.Products
			found = true
			break
		}
	}

	if !found {
		log.Fatalf("Factory with ID %d not found in %s!", *factoryID, *configPath)
	}

	fmt.Printf("Started simulator for Factory ID: %d (Number of products: %d)\n", *factoryID, len(myProducts))

	fs := NewFactorySimulator(*factoryID, myProducts, ch)
	go fs.Start()

	// ===== VEHICLE SIMULATOR =====
	fmt.Println("🚛 Initializing vehicle simulator...")

	config, err := LoadConfig("config/vehicle_config.json")
	var vehicleID int

	if err == nil && config.UseConfigID {
		fmt.Printf("🔧 Config mode: Using fixed Vehicle ID %d for testing\n", config.TestVehicleID)
		vehicleID = config.TestVehicleID
	} else {
		fmt.Println("🎲 Random mode: Selecting vehicle from DB...")
		vehicleID = GetVehicleByID(db, vehicleID)
	}

	if vehicleID == 0 {
		fmt.Println("⚠️ No valid vehicle ID. Simulation skipped.")
	} else {
		route := GetRandomCoordinates(db)

		if len(route) > 0 {
			fmt.Printf("🆕 Starting simulation for Vehicle ID: %d (Route: %d waypoints)\n", vehicleID, len(route))

			v := NewVehicleSimulator(vehicleID, route, ch)
			go v.Start()
		} else {
			fmt.Printf("⚠️ Could not generate route for Vehicle %d. Check 'locations' table.\n", vehicleID)
		}
	}

	fmt.Println("✅ All systems active. Press Ctrl+C to stop.")
	select {}
}
