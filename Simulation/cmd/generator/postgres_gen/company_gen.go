package postgres_gen

import (
	"bufio"
	"fmt"
	"math/rand"
	"os"
	"path/filepath"
	"time"
)

func GenerateCompanyAndUserPostgresData() {
	fmt.Println("--> Generišem 2M Kupaca, 2M Firmi, 40k Magacina...")
	r := rand.New(rand.NewSource(time.Now().UnixNano()))

	targetDir := "../../../Data/data_bulk"
	err := os.MkdirAll(targetDir, os.ModePerm)
	if err != nil {
		fmt.Printf("Greška pri kreiranju foldera: %v\n", err)
		return
	}

	// 1. FAJLOVI ZA KORISNIKE (Kupce)
	fUserAcc, _ := os.Create(filepath.Join(targetDir, "user_accounts_pg.csv"))
	fPersons, _ := os.Create(filepath.Join(targetDir, "persons_pg.csv"))
	fAppUser, _ := os.Create(filepath.Join(targetDir, "app_users_pg.csv"))
	fCustomers, _ := os.Create(filepath.Join(targetDir, "customers_pg.csv"))

	wUA := bufio.NewWriter(fUserAcc)
	wP := bufio.NewWriter(fPersons)
	wAU := bufio.NewWriter(fAppUser)
	wC := bufio.NewWriter(fCustomers)

	passHash := "$2a$12$2BjbOilpwg2mJ4aowasUTuymYiolF6e5NXo.bImP58h2xcT77opvK" // p123
	numCustomers := 2000000
	startID := 10 // Krećemo od 10 da ne gazimo tvoje iz data.sql

	fmt.Println("  -> Pišem korisnike...")
	for i := 0; i < numCustomers; i++ {
		id := startID + i
		// user_accounts: id, email, password, status, role, activated, password_changed
		fmt.Fprintf(wUA, "%d,customer%d@mail.com,%s,ACTIVE,CUSTOMER,true,true\n", id, id, passHash)
		// persons: id, first_name, last_name, profile_image, account_id
		fmt.Fprintf(wP, "%d,Ime%d,Prezime%d,default.png,%d\n", id, id, id, id)
		// app_user: id
		fmt.Fprintf(wAU, "%d\n", id)
		// customers: id
		fmt.Fprintf(wC, "%d\n", id)

		if i > 0 && i%500000 == 0 {
			fmt.Printf("     Progres kupci: %d / %d\n", i, numCustomers)
		}
	}
	wUA.Flush()
	wP.Flush()
	wAU.Flush()
	wC.Flush()
	fUserAcc.Close()
	fPersons.Close()
	fAppUser.Close()
	fCustomers.Close()

	// 2. FAJLOVI ZA KOMPANIJE
	fmt.Println("  -> Pišem kompanije...")
	fComp, _ := os.Create(filepath.Join(targetDir, "companies_pg.csv"))
	wComp := bufio.NewWriter(fComp)

	numCompanies := 2000000
	compID := 20 // Preskačemo prvih 16 iz tvog data.sql

	// Specijalni zahtev: Prvi generisani kupac (ID 10) dobija 105 firmi
	for i := 0; i < 105; i++ {
		// id, owner_id, name, address, city, country, status, rejection_reason, created_at, version
		fmt.Fprintf(wComp, "%d,10,VIP Firma %d,VIP Adresa %d,Novi Sad,Srbija,APPROVED,,2025-01-01 10:00:00,0\n",
			compID, compID, compID)
		compID++
	}

	// Ostale firme se dele ostalim kupcima (od ID 11 pa nadalje)
	ownerID := 11
	for i := 105; i < numCompanies; i++ {
		fmt.Fprintf(wComp, "%d,%d,Company %d,Adresa %d,Beograd,Srbija,APPROVED,,2025-01-01 10:00:00,0\n",
			compID, ownerID, compID, compID)
		compID++
		ownerID++
		if ownerID >= (startID + numCustomers) {
			ownerID = 10 // Ako zafali kupaca, vrtimo u krug
		}
		if i > 0 && i%500000 == 0 {
			fmt.Printf("     Progres kompanije: %d / %d\n", i, numCompanies)
		}
	}
	wComp.Flush()
	fComp.Close()

	// 3. FAJLOVI ZA MAGACINE I SEKTORE
	fmt.Println("  -> Pišem 40.000 magacina i sektore...")
	fWare, _ := os.Create(filepath.Join(targetDir, "warehouses_pg.csv"))
	fSect, _ := os.Create(filepath.Join(targetDir, "warehouse_sectors_pg.csv"))
	wWare := bufio.NewWriter(fWare)
	wSect := bufio.NewWriter(fSect)

	//numWarehouses := 40000
	//secNames := []string{"Engine Storage", "Battery Cell Hub", "Metal Press Zone", "Cabin Trim Zone", "Smart Electronics Bay"}
	//secID := 1
	/*
		for wID := 10; wID < numWarehouses+10; wID++ {
			locID := 1 + r.Intn(100) // Koristi tvojih 100 gradova (ID od 1 do 100)
			isOnline := "true"
			if r.Float32() > 0.8 {
				isOnline = "false"
			}

			// warehouses: id, name, address, location_id, is_online, last_heartbeat, version
			fmt.Fprintf(wWare, "%d,Magacin %d,Industrijska %d,%d,%s,,0\n", wID, wID, wID, locID, isOnline)

			// Kreiranje 3 sektora po magacinu
			for j := 0; j < 3; j++ {
				sName := secNames[r.Intn(len(secNames))]
				temp := -5.0 + r.Float64()*30.0
				// sectors: id, name, description, warehouse_id, last_temperature, last_measured_at
				fmt.Fprintf(wSect, "%d,%s,Sektor magacina %d,%d,%.2f,\n", secID, sName, wID, wID, temp)
				secID++
			}
		}*/
	numWarehouses := 40000
	// Mapiramo nazive sektora na njihove idealne temperaturne opsege {min, max}
	secConfigs := map[string][2]float64{
		"Engine Storage":        {18.0, 22.0},
		"Battery Cell Hub":      {10.0, 15.0},
		"Metal Press Zone":      {25.0, 35.0},
		"Cabin Trim Zone":       {20.0, 24.0},
		"Smart Electronics Bay": {19.0, 21.0},
		"Chemical & Paint Lab":  {4.0, 8.0},
	}

	// Pretvaramo ključeve u slajs za lakšu nasumičnu selekciju
	secNames := make([]string, 0, len(secConfigs))
	for name := range secConfigs {
		secNames = append(secNames, name)
	}

	secID := 1

	for wID := 10; wID < numWarehouses+10; wID++ {
		locID := 1 + r.Intn(100)
		isOnline := "true"
		if r.Float32() > 0.8 {
			isOnline = "false"
		}

		// JEDINSTVENI KOD: WH-VW-00015 (pogodno za pretragu)
		uniqueName := fmt.Sprintf("WH-VW-%05d", wID)
		address := fmt.Sprintf("Industrial Zone St. %d", wID)

		// Upis u warehouses CSV
		fmt.Fprintf(wWare, "%d,%s,%s,%d,%s,,0\n", wID, uniqueName, address, locID, isOnline)

		// Kreiranje 3 RAZLIČITA sektora po magacinu
		for j := 0; j < 3; j++ {
			sName := secNames[r.Intn(len(secNames))]

			// Izvlačimo specifičan opseg za taj tip sektora
			bounds := secConfigs[sName]
			minT, maxT := bounds[0], bounds[1]

			// Generišemo početnu temperaturu unutar TOG specifičnog opsega
			temp := minT + r.Float64()*(maxT-minT)

			description := fmt.Sprintf("Dedicated %s at %s", sName, uniqueName)

			// Upis u sectors CSV
			fmt.Fprintf(wSect, "%d,%s,%s,%d,%.2f,\n", secID, sName, description, wID, temp)
			secID++
		}
	}

	wWare.Flush()
	wSect.Flush()
	fWare.Close()
	fSect.Close()

	fmt.Println("v Svi fajlovi za kupce, firme i magacine su spremni!")
}
