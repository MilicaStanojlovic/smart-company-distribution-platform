package influxdb_gen

import (
	"context"
	"fmt"
	"math/rand"
	"time"

	influxdb2 "github.com/influxdata/influxdb-client-go/v2"
	"github.com/influxdata/influxdb-client-go/v2/domain"
)

func GenerateWarehouseHistoricalData(serverURL, token, org, bucket string, warehouseIDs []int) {
	client := influxdb2.NewClient(serverURL, token)
	defer client.Close()

	// 1. ČIŠĆENJE STARIH PODATAKA
	fmt.Println("🧹 Čišćenje starih temperaturnih podataka (warehouse_sector_telemetry)...")
	deleteAPI := client.DeleteAPI()
	startDel := time.Now().AddDate(-3, 0, 0)
	stopDel := time.Now()

	orgParam := &domain.Organization{Name: org}
	bucketParam := &domain.Bucket{Name: bucket}

	// Brišemo samo tvoj measurement da ne pokvarimo koleginicine podatke
	err := deleteAPI.Delete(context.Background(), orgParam, bucketParam, startDel, stopDel, "_measurement=\"warehouse_sector_telemetry\"")
	if err != nil {
		fmt.Printf(" [!] Greška pri brisanju: %v\n", err)
	}

	// 2. GENERISANJE
	writeAPI := client.WriteAPI(org, bucket)

	// Error logger
	go func() {
		for err := range writeAPI.Errors() {
			fmt.Printf(" [InfluxDB Error] %v\n", err)
		}
	}()

	const (
		sectorsPerWH  = 3
		years         = 2
		reportsPerDay = 144
		interval      = 10 * time.Minute
	)
	//totalDays := int(float64(years) * 365.25)
	totalDays := years * 365
	startGen := time.Now()

	for _, whID := range warehouseIDs {
		fmt.Printf("📦 Generisanje: Magacin %d\n", whID)

		for sIdx := 0; sIdx < sectorsPerWH; sIdx++ {
			// Mapiranje ID-eva sektora (WH 10 -> 1,2,3; WH 11 -> 4,5,6...)
			sectorID := (whID-10)*3 + sIdx + 1
			sectorName := fmt.Sprintf("Sector-%d", sectorID)

			// Različite bazne temperature za različite sektore
			baseTemp := 18.0
			if sIdx == 0 {
				baseTemp = 22.0
			} // Topliji sektor
			if sIdx == 1 {
				baseTemp = 5.0
			} // Hladnjača

			currentTime := time.Now().AddDate(-years, 0, 0)

			for d := 0; d < totalDays; d++ {
				for r := 0; r < reportsPerDay; r++ {
					// Simulacija realnog kretanja temperature (+/- šum i dnevna oscilacija)
					hour := currentTime.Hour()
					tempShift := 0.0
					if hour > 10 && hour < 18 {
						tempShift = 2.0
					} // Danju je malo toplije

					finalTemp := baseTemp + tempShift + (rand.Float64()*2 - 1.0)

					p := influxdb2.NewPoint("warehouse_sector_telemetry",
						map[string]string{
							"warehouse_id": fmt.Sprintf("%d", whID),
							"sector_id":    fmt.Sprintf("%d", sectorID),
						},
						map[string]interface{}{
							"sector_name": sectorName,
							"temperature": finalTemp,
							"status":      "ONLINE",
						},
						currentTime)

					writeAPI.WritePoint(p)
					currentTime = currentTime.Add(interval)
				}
				// Flush na svakih 30 dana da ne opteretimo RAM
				if d%30 == 0 {
					writeAPI.Flush()
				}
			}
		}
	}

	writeAPI.Flush()
	fmt.Printf("🏁 Sektori završeni! Vreme: %v\n", time.Since(startGen))
}
