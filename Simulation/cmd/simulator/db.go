package main

import (
	"database/sql"
	"fmt"
	"log"

	_ "github.com/lib/pq"
)

func ConnectToDB() *sql.DB {

	connStr := "host=localhost port=5432 user=postgres password=postgres dbname=SmartFactory sslmode=disable"

	db, err := sql.Open("postgres", connStr)
	if err != nil {
		log.Fatal(err)
	}

	err = db.Ping()
	if err != nil {
		log.Fatal("Cannot connect to database:", err)
	}

	fmt.Println("Successfully connected to Postgres!")
	return db
}

func GetRouteFromDB(db *sql.DB, cities []string) [][]float64 {
	var route [][]float64

	for _, city := range cities {
		var lat, lon float64
		err := db.QueryRow("SELECT latitude, longitude FROM locations WHERE city = $1", city).Scan(&lat, &lon)

		if err != nil {
			fmt.Printf("Warning: City '%s' not found in DB or error: %v\n", city, err)
			continue
		}

		route = append(route, []float64{lat, lon})
	}

	return route
}

func GetVehicleByID(db *sql.DB, targetID int) int {
	var id int

	query := "SELECT id FROM vehicles WHERE id = $1 LIMIT 1"

	err := db.QueryRow(query, targetID).Scan(&id)
	if err != nil {
		fmt.Printf("⚠️ Vozilo sa ID %d nije pronađeno u bazi: %v\n", targetID, err)
		return 0
	}
	return id
}

func GetRandomCoordinates(db *sql.DB) [][]float64 {
	rows, err := db.Query("SELECT latitude, longitude FROM locations ORDER BY RANDOM() LIMIT 10")
	if err != nil {
		fmt.Println("Greška pri uzimanju koordinata:", err)
		return nil
	}
	defer rows.Close()

	var route [][]float64
	for rows.Next() {
		var lat, lon float64
		if err := rows.Scan(&lat, &lon); err == nil {
			route = append(route, []float64{lat, lon})
		}
	}
	return route
}

type WarehouseWithSectors struct {
	WarehouseID int
	Sectors     []WarehouseSectorConfig
}

/*
func GetWarehousesWithSectors(db *sql.DB) []WarehouseWithSectors {

	query := `
	SELECT w.id,
	       s.id,
	       s.name
	FROM warehouses w
	JOIN warehouse_sectors s
	    ON s.warehouse_id = w.id
	ORDER BY w.id
	`

	rows, err := db.Query(query)
	if err != nil {
		fmt.Println(err)
		return nil
	}

	defer rows.Close()

	tempMap := make(map[int][]WarehouseSectorConfig)

	for rows.Next() {

		var warehouseID int
		var sectorID int
		var sectorName string

		rows.Scan(&warehouseID, &sectorID, &sectorName)

		tempMap[warehouseID] =
			append(tempMap[warehouseID],
				WarehouseSectorConfig{
					SectorId:   sectorID,
					SectorName: sectorName,
					TargetTemp: 20.0,
				})
	}

	var result []WarehouseWithSectors

	for id, sectors := range tempMap {

		result = append(result,
			WarehouseWithSectors{
				WarehouseID: id,
				Sectors:     sectors,
			})
	}

	return result
}*/
