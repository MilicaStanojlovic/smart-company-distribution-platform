package postgres_gen

import (
	"fmt"
	"math/rand"
)

// GenerateRandomPlate generiše tablicu u formatu HFD-DS-323
func GenerateRandomPlate() string {
	// Prvi blok: 3 velika slova
	letters1 := make([]byte, 3)
	for i := range letters1 {
		letters1[i] = byte(rand.Intn(26) + 'A')
	}

	// Drugi blok: 2 velika slova
	letters2 := make([]byte, 2)
	for i := range letters2 {
		letters2[i] = byte(rand.Intn(26) + 'A')
	}

	// Treći blok: 3 cifre (000-999)
	digits := rand.Intn(1000)

	return fmt.Sprintf("%s-%s-%03d", string(letters1), string(letters2), digits)
}

// Pomoćna funkcija za koordinate (da ti ostane u vehicle_utils.go)
func RandomSrbijaCoords() (float64, float64) {
	lat := 43.5 + rand.Float64()*2.5
	lon := 19.0 + rand.Float64()*3.0
	return lat, lon
}
