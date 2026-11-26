package main

import (
	"Simulation/cmd/generator/influxdb_gen"
	"fmt"
)

func main() {
	//start := time.Now()
	//fmt.Println("=== Započinjem generisanje podataka ===")

	//postgres_gen.GenerateVehiclePostgresData()
	//postgres_gen.GenerateCompanyAndUserPostgresData()

	//fmt.Printf("\n=== Završeno za: %v ===\n", time.Since(start))
	//start := time.Now()
	fmt.Println("=== Započinjem generisanje podataka ===")

	const (
		url    = "http://localhost:8086"
		token  = "nas-divni-krasni-token-tima-22"
		org    = "nwt"
		bucket = "measurements"
	)

	// ===== VEHICLE DATA GENERATOR =====

	vehicleIDs := make([]int, 0)
	for i := 13; i <= 112; i++ {
		vehicleIDs = append(vehicleIDs, i)
	}

	fmt.Println("🌟 IoT Historical Data Generator 🌟")

	influxdb_gen.GenerateVehicleHistoricalData(url, token, org, bucket, vehicleIDs)

	//postgres_gen.GenerateVehiclePostgresData()
	//postgres_gen.GenerateCompanyAndUserPostgresData()

	// ===== WAREHOUSE DATA (Tvoj deo) =====
	//warehouseIDs := make([]int, 0)
	//for i := 10; i <= 109; i++ { // Generiše za prvih 100 magacina (od ID 10)
	//	warehouseIDs = append(warehouseIDs, i)
	//}
	//fmt.Println("\n🏭 Započinjem generisanje podataka za magacine...")
	//influxdb_gen.GenerateWarehouseHistoricalData(url, token, org, bucket, warehouseIDs)
	//
	//fmt.Printf("\n=== SVE ZAVRŠENO ZA: %v ===\n", time.Since(start))
}
