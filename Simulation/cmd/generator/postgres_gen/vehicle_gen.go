package postgres_gen

import (
	"bufio"
	"fmt"
	"math/rand"
	"os"
	"path/filepath"
	"time"
)

type CityLoc struct {
	Name    string
	Country string
	Lat     float64
	Lon     float64
}

type ModelInfo struct {
	Make  string
	Model string
}

func GenerateVehiclePostgresData() {
	fmt.Println("--> Generišem Postgres CSV fajlove za logistiku...")

	// Novi način za random (Go 1.20+)
	r := rand.New(rand.NewSource(time.Now().UnixNano()))

	// Putanja do foldera - osiguravamo da postoji
	targetDir := "../../../Data/data_bulk"
	err := os.MkdirAll(targetDir, os.ModePerm)
	if err != nil {
		fmt.Printf("Greška pri kreiranju foldera: %v\n", err)
		return
	}

	// 1. DEFINICIJA GRADOVA (Evropa + Rusija) - TAČNO 100 GRADOVA
	cities := []CityLoc{
		// SRBIJA & REGION (12)
		{"Novi Sad", "Srbija", 45.2671, 19.8335}, {"Beograd", "Srbija", 44.7866, 20.4489},
		{"Niš", "Srbija", 43.3209, 21.8958}, {"Kragujevac", "Srbija", 44.0165, 20.9189},
		{"Subotica", "Srbija", 46.1005, 19.6639}, {"Čačak", "Srbija", 43.8914, 20.3502},
		{"Banja Luka", "BiH", 44.7722, 17.1910}, {"Sarajevo", "BiH", 43.8563, 18.4131},
		{"Podgorica", "Crna Gora", 42.4304, 19.2594}, {"Zagreb", "Hrvatska", 45.8150, 15.9819},
		{"Ljubljana", "Slovenija", 46.0569, 14.5058}, {"Skoplje", "Makedonija", 41.9973, 21.4280},

		// RUSIJA (Od zapada do Urala) (17)
		{"Moscow", "Rusija", 55.7558, 37.6173}, {"Saint Petersburg", "Rusija", 59.9343, 30.3351},
		{"Novosibirsk", "Rusija", 55.0084, 82.9357}, {"Ekaterinburg", "Rusija", 56.8389, 60.6057},
		{"Kazan", "Rusija", 55.8304, 49.0661}, {"Nizhny Novgorod", "Rusija", 56.3269, 44.0059},
		{"Chelyabinsk", "Rusija", 55.1644, 61.4368}, {"Samara", "Rusija", 53.2001, 50.1500},
		{"Omsk", "Rusija", 54.9885, 73.3241}, {"Rostov-on-Don", "Rusija", 47.2357, 39.7015},
		{"Ufa", "Rusija", 54.7388, 55.9721}, {"Krasnoyarsk", "Rusija", 56.0153, 92.8932},
		{"Voronezh", "Rusija", 51.6720, 39.1843}, {"Volgograd", "Rusija", 48.7080, 44.5133},
		{"Perm", "Rusija", 58.0105, 56.2502}, {"Ulyanovsk", "Rusija", 54.3141, 48.4031},
		{"Tyumen", "Rusija", 57.1522, 65.5272},

		// NEMAČKA & AUSTRIJA (13)
		{"Berlin", "Nemačka", 52.5200, 13.4050}, {"Munich", "Nemačka", 48.1351, 11.5820},
		{"Hamburg", "Nemačka", 53.5511, 9.9937}, {"Frankfurt", "Nemačka", 50.1109, 8.6821},
		{"Stuttgart", "Nemačka", 48.7758, 9.1829}, {"Cologne", "Nemačka", 50.9375, 6.9603},
		{"Düsseldorf", "Nemačka", 51.2277, 6.7735}, {"Leipzig", "Nemačka", 51.3397, 12.3731},
		{"Dresden", "Nemačka", 51.0504, 13.7373}, {"Vienna", "Austrija", 48.2082, 16.3738},
		{"Salzburg", "Austrija", 47.8095, 13.0550}, {"Innsbruck", "Austrija", 47.2692, 11.4041},
		{"Graz", "Austrija", 47.0707, 15.4395},

		// FRANCUSKA & UK & BENELUX (16)
		{"Paris", "Francuska", 48.8566, 2.3522}, {"Lyon", "Francuska", 45.7640, 4.8357},
		{"Marseille", "Francuska", 43.2965, 5.3698}, {"Toulouse", "Francuska", 43.6047, 1.4442},
		{"Nice", "Francuska", 43.7102, 7.2620}, {"Strasbourg", "Francuska", 48.5734, 7.7521},
		{"London", "UK", 51.5074, -0.1278}, {"Manchester", "UK", 53.4808, -2.2426},
		{"Birmingham", "UK", 52.4862, -1.8904}, {"Edinburgh", "UK", 55.9533, -3.1883},
		{"Glasgow", "UK", 55.8642, -4.2518}, {"Liverpool", "UK", 53.4084, -2.9916},
		{"Amsterdam", "Holandija", 52.3676, 4.9041}, {"Brussels", "Belgija", 50.8503, 4.3517},
		{"Antwerp", "Belgija", 51.2194, 4.4025}, {"Luxembourg", "Luksemburg", 49.6117, 6.1319},

		// ŠPANIJA & PORTUGAL & ITALIJA (16)
		{"Madrid", "Španija", 40.4168, -3.7038}, {"Barcelona", "Španija", 41.3851, 2.1734},
		{"Valencia", "Španija", 39.4699, -0.3763}, {"Seville", "Španija", 37.3891, -5.9845},
		{"Bilbao", "Španija", 43.2630, -2.9350}, {"Málaga", "Španija", 36.7213, -4.4214},
		{"Lisbon", "Portugal", 38.7223, -9.1393}, {"Porto", "Portugal", 41.1579, -8.6291},
		{"Rome", "Italija", 41.9028, 12.4964}, {"Milan", "Italija", 45.4642, 9.1900},
		{"Naples", "Italija", 40.8518, 14.2681}, {"Turin", "Italija", 45.0703, 7.6869},
		{"Florence", "Italija", 43.7696, 11.2558}, {"Venice", "Italija", 45.4408, 12.3155},
		{"Bologna", "Italija", 44.4949, 11.3426}, {"Genoa", "Italija", 44.4056, 8.9463},

		// POLJSKA, ČEŠKA, MAĐARSKA, RUMUNIJA, BUGARSKA, TURSKA (12)
		{"Warsaw", "Poljska", 52.2297, 21.0122}, {"Kraków", "Poljska", 50.0647, 19.9450},
		{"Wrocław", "Poljska", 51.1079, 17.0385}, {"Poznań", "Poljska", 52.4064, 16.9252},
		{"Prague", "Češka", 50.0755, 14.4378}, {"Brno", "Češka", 49.1951, 16.6068},
		{"Budapest", "Mađarska", 47.4979, 19.0402}, {"Debrecen", "Mađarska", 47.5316, 21.6273},
		{"Bucharest", "Rumunija", 44.4268, 26.1025}, {"Cluj-Napoca", "Rumunija", 46.7712, 23.5859},
		{"Sofia", "Bugarska", 42.6977, 23.3219}, {"Istanbul", "Turska", 41.0082, 28.9784},

		// SKANDINAVIJA, UKRAJINA & OSTALO (14)
		{"Stockholm", "Švedska", 59.3293, 18.0686}, {"Oslo", "Norveška", 59.9139, 10.7522},
		{"Helsinki", "Finska", 60.1699, 24.9384}, {"Copenhagen", "Danska", 55.6761, 12.5683},
		{"Zurich", "Švajcarska", 47.3769, 8.5417}, {"Geneva", "Švajcarska", 46.2044, 6.1432},
		{"Athens", "Grčka", 37.9838, 23.7275}, {"Dublin", "Irska", 53.3498, -6.2603},
		{"Vilnius", "Litvanija", 54.6872, 25.2797}, {"Riga", "Latvija", 56.9496, 24.1052},
		{"Tallinn", "Estonija", 59.4370, 24.7535}, {"Kyiv", "Ukrajina", 50.4501, 30.5234},
		{"Lviv", "Ukrajina", 49.8397, 24.0297}, {"Odesa", "Ukrajina", 46.4825, 30.7233},
	}

	// 2. DEFINICIJA VOZNOG PARKA (Dostavna i teretna vozila)
	vehicleData := []ModelInfo{
		{"Mercedes-Benz", "Sprinter"}, {"Mercedes-Benz", "Vito"}, {"Mercedes-Benz", "Atego"},
		{"Iveco", "Daily"}, {"Iveco", "Eurocargo"}, {"Ford", "Transit"},
		{"Renault", "Master"}, {"Renault", "Kangoo"}, {"Volkswagen", "Crafter"},
		{"Volkswagen", "Transporter"}, {"MAN", "TGE"}, {"MAN", "TGX"},
		{"Volvo", "FH16"}, {"Scania", "R-Series"}, {"KAMAZ", "65115"},
		{"GAZ", "Gazelle"}, {"Škoda", "Praktik"}, {"Fiat", "Ducato"},
	}

	// --- GENERISANJE LOKACIJA ---
	fLoc, err := os.Create(filepath.Join(targetDir, "locations_pg.csv"))
	if err != nil {
		fmt.Printf("Greška pri kreiranju locations_pg.csv: %v\n", err)
		return
	}
	wLoc := bufio.NewWriter(fLoc)
	for i, c := range cities {
		fmt.Fprintf(wLoc, "%d,%s,%s,%.6f,%.6f\n", i+1, c.Name, c.Country, c.Lat, c.Lon)
	}
	wLoc.Flush()
	fLoc.Close()

	// --- GENERISANJE MAKES I MODELS ---
	fMakes, _ := os.Create(filepath.Join(targetDir, "makes_pg.csv"))
	fModels, _ := os.Create(filepath.Join(targetDir, "models_pg.csv"))
	wMakes := bufio.NewWriter(fMakes)
	wModels := bufio.NewWriter(fModels)

	makesMap := make(map[string]int)
	makeID := 1
	modelID := 1

	for _, v := range vehicleData {
		if _, exists := makesMap[v.Make]; !exists {
			makesMap[v.Make] = makeID
			fmt.Fprintf(wMakes, "%d,%s\n", makeID, v.Make)
			makeID++
		}
		fmt.Fprintf(wModels, "%d,%s,%d\n", modelID, v.Model, makesMap[v.Make])
		modelID++
	}
	wMakes.Flush()
	wModels.Flush()
	fMakes.Close()
	fModels.Close()

	// --- GENERISANJE 100,000 VOZILA ---
	fVeh, err := os.Create(filepath.Join(targetDir, "vehicles_pg.csv"))
	if err != nil {
		fmt.Printf("Greška pri kreiranju vehicles_pg.csv: %v\n", err)
		return
	}
	wVeh := bufio.NewWriter(fVeh)
	numVehicles := 100000
	startID := 13

	// 🛑 DODATO: Mapa koja pamti koje su tablice već iskorišćene
	usedPlates := make(map[string]bool)

	for i := 0; i < numVehicles; i++ {
		id := startID + i
		randModel := 1 + r.Intn(modelID-1)
		randCity := cities[r.Intn(len(cities))]

		// 🛑 DODATO: Vrtimo petlju dok god ne dobijemo unikatnu tablicu
		var plate string
		for {
			plate = GenerateRandomPlate()
			if !usedPlates[plate] {
				usedPlates[plate] = true // Beležimo da je sada iskorišćena
				break                    // Prekidamo petlju jer smo našli unikatnu
			}
		}

		weight := 1000 + r.Intn(15000)

		// SQL red: id, version, license_plate, model_id, max_weight, current_latitude, current_longitude, last_heartbeat, vehicle_status, is_online, status_note
		fmt.Fprintf(wVeh, "%d,0,%s,%d,%d,%.6f,%.6f,,0,false,\n",
			id, plate, randModel, weight, randCity.Lat, randCity.Lon)

		if i%25000 == 0 {
			fmt.Printf("Progres vozila: %d%%\n", (i*100)/numVehicles)
		}
	}
	wVeh.Flush()
	fVeh.Close()
	fmt.Println("v Svi CSV fajlovi su spremni u data_bulk!")
}
