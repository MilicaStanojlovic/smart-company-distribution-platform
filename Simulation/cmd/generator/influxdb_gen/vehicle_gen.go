package influxdb_gen

import (
	"context"
	"fmt"
	"math/rand"
	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go/v2"
	"github.com/influxdata/influxdb-client-go/v2/domain"
)

func GenerateVehicleHistoricalData(serverURL, token, org, bucket string, vehicleIDs []int) {
	client := influxdb2.NewClient(serverURL, token)
	defer client.Close()

	// 1. ČIŠĆENJE BAZE
	fmt.Println("🧹 Čišćenje starih podataka iz InfluxDB-a...")

	deleteAPI := client.DeleteAPI()

	startDel := time.Now().AddDate(-5, 0, 0)
	stopDel := time.Now()

	orgParam := &domain.Organization{Name: org}
	bucketParam := &domain.Bucket{Name: bucket}

	err := deleteAPI.Delete(context.Background(), orgParam, bucketParam, startDel, stopDel, "_measurement=\"vehicle_telemetry\"")

	if err != nil {
		fmt.Printf(" [!] Greška pri brisanju: %v\n", err)
	} else {
		fmt.Println(" ✅ Stari podaci su uspešno obrisani.")
	}

	// 2. GENERISANJE NOVIH PODATAKA
	writeAPI := client.WriteAPI(org, bucket)
	go func() {
		for err := range writeAPI.Errors() {
			fmt.Printf(" [InfluxDB Error] %v\n", err)
		}
	}()

	fmt.Printf("🚀 Pokretanje generatora za %d vozila (5 godina istorije)...\n", len(vehicleIDs))
	startGen := time.Now()

	const (
		years         = 5
		reportsPerDay = 144
		interval      = 10 * time.Minute
	)
	totalDays := years * 365

	for _, vID := range vehicleIDs {
		fmt.Printf("🚛 Generisanje: Vozilo %d\n", vID)
		currentTime := time.Now().AddDate(-years, 0, 0)

		for d := 0; d < totalDays; d++ {
			// Faktor za vikend: 40% šanse da vozilo uopšte ne vozi subotom/nedeljom
			isWeekend := currentTime.Weekday() == time.Saturday || currentTime.Weekday() == time.Sunday
			weekendOff := isWeekend && rand.Float64() < 0.4

			for r := 0; r < reportsPerDay; r++ {
				var distance float64
				hour := currentTime.Hour()

				// LOGIKA KRETANJA:
				// 1. Ako je noć (22h - 06h) -> 0 km
				// 2. Ako je "slobodan" vikend -> 0 km
				// 3. Inače -> nasumična distanca
				if hour >= 6 && hour <= 22 && !weekendOff {
					// Distanca između dva javljanja: 3km do 12km
					distance = 3.0 + rand.Float64()*9.0
				} else {
					distance = 0.0
				}

				p := influxdb2.NewPoint("vehicle_telemetry",
					map[string]string{"vehicle_id": fmt.Sprintf("%d", vID)},
					map[string]interface{}{
						"distance": distance,
						"speed":    distance * 6.0, // km/h (distanca u 10min * 6)
					},
					currentTime)

				writeAPI.WritePoint(p)
				currentTime = currentTime.Add(interval)
			}

			// Periodični flush radi uštede RAM-a
			if d%50 == 0 {
				writeAPI.Flush()
			}
		}
	}

	writeAPI.Flush()
	fmt.Printf("🏁 Završeno! Ukupno vreme: %v\n", time.Since(startGen))
}
