from locust import HttpUser, task, between, events
import random
import json

# class WarehouseDetailStressTest(HttpUser):
#     host = "http://localhost:8087"
#     wait_time = between(1, 2)
#     headers = None

#     def on_start(self):
#         """ Izvršava se jednom pri startu svakog korisnika - Login za token """
#         login_data = {
#             "email": "jovan.jovanovic@example.com", 
#             "password": "eo123"
#         }
#         response = self.client.post("/api/auth/login", json=login_data)
#         if response.status_code == 200:
#             # Proveri da li tvoj backend vraća 'jwt', 'token' ili 'accessToken'
#             token = response.json().get("jwt") or response.json().get("token")
#             self.headers = {"Authorization": f"Bearer {token}"}
#         else:
#             print(f"Login failed for test user: {response.status_code}")

    # @task
    # def get_warehouse_by_id(self):
    #     """ Testira GET /api/warehouses/{id} sa nasumičnim ID-em """
    #     if self.headers:
    #         # Smanjeni opseg: od 10 do npr. 500 (prilagodi po potrebi)
    #         warehouse_id = random.randint(10, 500)
            
    #         with self.client.get(f"/api/warehouses/{warehouse_id}", 
    #                              headers=self.headers, 
    #                              catch_response=True) as response:
    #             if response.status_code == 200:
    #                 response.success()
    #             elif response.status_code == 404:
    #                 # Ignorišemo 404 kao grešku jer možda ID ne postoji u bazi
    #                 response.success() 
    #             else:
    #                 response.failure(f"Failed to fetch warehouse {warehouse_id}: {response.status_code}")
    # @task(1)
    # def update_warehouse(self):
    #     """ Testira PUT /api/warehouses/{id} (Multipart zahtev) """
    #     if self.headers:
    #         # Biramo nasumičan ID za ažuriranje
    #         warehouse_id = random.randint(10, 500)
            
    #         # Podaci koji odgovaraju tvom WarehouseCreateUpdateDTO
    #         data = {
    #             "name": f"Updated_Name_{random.randint(1, 1000)}",
    #             "address": "Nova Adresa 123",
    #             "locationId": "1", # Proveri da li ovaj ID lokacije postoji u bazi
    #             "sectorsJson": "[]" 
    #         }
            
    #         # Simulacija slike (fajla) - Spring Boot očekuje @ModelAttribute i Multipart
    #         # "image" mora biti naziv polja u tvom DTO-u ili @RequestPart-u
    #         fake_image = ("update.jpg", b"fake_binary_data_for_update", "image/jpeg")
    #         files = {"image": fake_image}

    #         # Slanje PUT zahteva sa Multipart podacima
    #         # Locust automatski postavlja ispravan Boundary u Content-Type
    #         with self.client.put(
    #             f"/api/warehouses/{warehouse_id}", 
    #             data=data, 
    #             files=files, 
    #             headers=self.headers,
    #             catch_response=True
    #         ) as response:
    #             if response.status_code == 200:
    #                 response.success()
    #             elif response.status_code == 404:
    #                 response.success() # Ako magacin ne postoji, ne smatramo greškom servera
    #             else:
    #                 response.failure(f"Update failed for ID {warehouse_id}: {response.status_code}")
                    
# class LoginStressTest(HttpUser):
#     host = "http://localhost:8087"
#     # Smanji wait_time na (1, 2) da bi brže slala zahteve i stvarno opteretila procesor
#     wait_time = between(1, 2)

#     @task
#     def test_login_endpoint(self):
#         """ Testira samo brzinu AuthController.login metode """
#         payload = {
#             "email": "jovan.jovanovic@example.com", 
#             "password": "eo123"
#         }
        
#         # Koristimo catch_response=True da bismo u Locustu videli ako krene da baca greške
#         with self.client.post("/api/auth/login", json=payload, catch_response=True) as response:
#             if response.status_code == 200:
#                 response.success()
#             else:
#                 response.failure(f"Login failed: {response.status_code}")

# class NewUserRegistration(HttpUser):
#     host = "http://localhost:8087"
#     weight = 1  # Registracija se obično dešava ređe nego login/pretraga
#     wait_time = between(5, 10) # Novi korisnik ne klikće register svake sekunde

#     @task
#     def register_user(self):
#         # Generišemo unikatan email da ne bismo dobili 400 Bad Request (Duplicate)
#         user_id = random.randint(1000, 9999)
#         #email = f"test_user_{user_id}@example.com"
#         import time

#         # U metodi register_user:
#         timestamp = int(time.time() * 1000) # Milisekunde
#         email = f"user_{timestamp}_{random.randint(1, 999)}@example.com"
#         # Podaci moraju odgovarati @RequestPart imenima iz tvog AuthController-a
#         data = {
#             "firstName": "Test",
#             "lastName": "Korisnik",
#             "email": email,
#             "password": "password123"
#         }

#         # Simulacija male slike u memoriji (fake image file)
#         fake_image = ("profile.jpg", b"fakebinarydata", "image/jpeg")
#         files = {"profileImage": fake_image}

#         # Šaljemo MULTIPART zahtev
#         response = self.client.post(
#             "/api/auth/register", 
#             data=data, 
#             files=files
#         )

#         if response.status_code == 200:
#             print(f"USPEH: Registrovan {email}")
            
            
# --- ZAJEDNIČKA FUNKCIJA ZA LOGIN ---
def login_and_get_token(client, email, password):
    response = client.post("/api/auth/login", json={"email": email, "password": password})
    if response.status_code == 200:
        json_resp = response.json()
        return json_resp.get("accessToken") or json_resp.get("token")
    return None

# class WarehouseManager(HttpUser):
#     host = "http://localhost:8087"
#     weight = 1 
#     wait_time = between(2, 4)
    
#     # Inicijalizujemo headers na None da izbegnemo greške
#     headers = None

#     def on_start(self):
#         """ Logika za login koja izvlači 'jwt' iz odgovora """
#         login_data = {
#             "email": "jovan.jovanovic@example.com", 
#             "password": "eo123"
#         }
        
#         # Direktno radimo login unutar on_start da budemo sigurni u putanju
#         with self.client.post("/api/auth/login", json=login_data, catch_response=True) as response:
#             if response.status_code == 200:
#                 # KLJUČNA IZMENA: Proveri da li je u Javi polje 'jwt' ili 'token'
#                 token = response.json().get("jwt") 
                
#                 if token:
#                     self.headers = {
#                         "Authorization": f"Bearer {token}"
#                         # Content-Type NE STAVLJAJ ovde, Locust će ga sam staviti za Multipart
#                     }
#                     print(f"Successfully logged in - Token acquired")
#                 else:
#                     response.failure("Login OK, ali 'jwt' polje nedostaje u JSON-u")
#                     print("DEBUG: Odgovor servera:", response.text)
#             else:
#                 response.failure(f"Login failed with status {response.status_code}")
#                 print(f"Login FAILED - Status: {response.status_code}")

#     @task(1)  # TOP RADI
#     def create_warehouse(self):
#         """ Kreiranje magacina - izvršava se samo ako je login uspeo """
        
#         # 1. Provera da li imamo header (da ne šaljemo Bearer None)
#         if not self.headers:
#             return

#         # 2. Podaci za DTO
#         data = {
#             "name": f"Magacin_{random.randint(1000, 9999)}", # Veći opseg za svaki slučaj
#             "address": "Bulevar Oslobodjenja 12",
#             "locationId": 1,  # OBAVEZNO: Stavi ID koji stvarno postoji u tvojoj bazi!
#             "sectorsJson": "[]"
#         }

#         # 3. Slika (Proveri da li se polje u WarehouseCreateUpdateDTO zove baš "image")
#         fake_image = ("warehouse.jpg", b"fake_binary_data", "image/jpeg")
#         files = {"image": fake_image} 

#         # 4. Slanje zahteva
#         # Locust će sam dodati 'multipart/form-data' boundary
#         self.client.post("/api/warehouses", data=data, files=files, headers=self.headers)

    # @task(3)
    # def search_warehouses(self):
    #     self.client.get("/api/warehouses?search=A&page=0&size=20", headers=self.headers)



# # --- KORISNIK 2: KUPAC (Kreira narudžbine i gleda istoriju) ---
# class CustomerUser(HttpUser):
#     host = "http://localhost:8087"
#     weight = 5  # Više kupaca nego menadžera (realniji scenario)
#     wait_time = between(1, 3)

#     def on_start(self):
#         token = login_and_get_token(self.client, "milan.milanovic@example.com", "p123")
#         self.headers = {"Authorization": f"Bearer {token}"}

#     @task(3)
#     def create_order(self):
#         """ Kupac kreira narudžbinu - KORISTIMO VALIDNE ID-eve """
#         payload = {
#             "companyId": random.randint(20, 25), # Počinje od 20
#             "items": [
#                 {"productId": 1, "quantity": 1}
#             ]
#         }
#         self.client.post("/api/orders", json=payload, headers=self.headers)
   
#     @task(2)
#     def get_my_orders(self):
#         cust_id = 3 # Ili izvuci iz tokena ako tvoj API traži
#         self.client.get(f"/api/orders/customer/{cust_id}", headers=self.headers)




# class IndustrySimulator(HttpUser):
#     host = "http://localhost:8087"
#     weight = 2
#     wait_time = between(0.5, 1) # Simulatori stalno šalju podatke
#     headers = None
    # def on_start(self):
    #     """ Simulator mora da se prijavi da bi dobio token """
    #     # Koristimo tvoju pomoćnu funkciju ili direktan login
    #     token = login_and_get_token(self.client, "jovan.jovanovic@example.com", "eo123")
    #     if token:
    #         self.headers = {"Authorization": f"Bearer {token}"}
    #     else:
    #         print("IndustrySimulator failed to login!")
    
    # def on_start(self):
    #     """ Logika za login koja izvlači 'jwt' iz odgovora """
    #     login_data = {
    #         "email": "jovan.jovanovic@example.com", 
    #         "password": "eo123"
    #     }
        
    #     # Direktno radimo login unutar on_start da budemo sigurni u putanju
    #     with self.client.post("/api/auth/login", json=login_data, catch_response=True) as response:
    #         if response.status_code == 200:
    #             # KLJUČNA IZMENA: Proveri da li je u Javi polje 'jwt' ili 'token'
    #             token = response.json().get("jwt") 
                
    #             if token:
    #                 self.headers = {
    #                     "Authorization": f"Bearer {token}"
    #                     # Content-Type NE STAVLJAJ ovde, Locust će ga sam staviti za Multipart
    #                 }
    #                 print(f"Successfully logged in - Token acquired")
    #             else:
    #                 response.failure("Login OK, ali 'jwt' polje nedostaje u JSON-u")
    #                 print("DEBUG: Odgovor servera:", response.text)
    #         else:
    #             response.failure(f"Login failed with status {response.status_code}")
    #             print(f"Login FAILED - Status: {response.status_code}")

    # @task
    # def post_telemetry(self):
    #     payload = {
    #         "warehouseId": random.randint(10, 110),
    #         "sectorId": random.randint(1, 300),
    #         "temperature": random.uniform(18.0, 24.0),
    #         "status": "ONLINE"
    #     }
    #     self.client.post("/api/simulation/warehouse/telemetry", json=payload)
    # @task(2)
    # def get_temperature_history(self):
    #     """ 
    #     Testira InfluxDB agregaciju podataka.
    #     Putanja: /api/simulation/{id}/sectors/{sectorId}/temperature-history?period=1W
    #     """
    #     if self.headers:
    #         # Nasumični ID-evi magacina i sektora da ne bi stalno keširao isti rezultat
    #         warehouse_id = random.randint(10, 110)
    #         sector_id = random.randint(1, 300)
            
    #         # Testiramo različite periode jer oni različito opterećuju InfluxDB (1 dan, 1 nedelja, 1 mesec)
    #         period = random.choice(["1D", "1W", "1M"])
            
    #         endpoint = f"/api/simulation/{warehouse_id}/sectors/{sector_id}/temperature-history?period={period}"
            
    #         with self.client.get(endpoint, headers=self.headers, catch_response=True) as response:
    #             if response.status_code == 200:
    #                 response.success()
    #             elif response.status_code == 404:
    #                 response.success() # Normalno je da neki sektor nema istoriju još uvek
    #             else:
    #                 response.failure(f"InfluxDB Query failed: {response.status_code}")
        
        
class CustomerOrderTest(HttpUser):
    host = "http://localhost:8087"
    wait_time = between(1, 3)
    headers = None

    def on_start(self):
        """ Logika za login koja izvlači 'jwt' iz odgovora """
        login_data = {
            "email": "milan.milanovic@example.com", 
            "password": "p123"
        }
        
        # Direktno radimo login unutar on_start da budemo sigurni u putanju
        with self.client.post("/api/auth/login", json=login_data, catch_response=True) as response:
            if response.status_code == 200:
                # KLJUČNA IZMENA: Proveri da li je u Javi polje 'jwt' ili 'token'
                token = response.json().get("jwt") 
                
                if token:
                    self.headers = {
                        "Authorization": f"Bearer {token}"
                        # Content-Type NE STAVLJAJ ovde, Locust će ga sam staviti za Multipart
                    }
                    print(f"Successfully logged in - Token acquired")
                else:
                    response.failure("Login OK, ali 'jwt' polje nedostaje u JSON-u")
                    print("DEBUG: Odgovor servera:", response.text)
            else:
                response.failure(f"Login failed with status {response.status_code}")
                print(f"Login FAILED - Status: {response.status_code}")


    # @task(3)
    # def view_order_history(self):
    #     """ 
    #     Testira GET /api/orders/customer/{customerId}
    #     """
    #     if self.headers:
    #         # Koristimo ID 7 jer smo njega ubacili kao owner_id/customer
    #         customer_id = 7 
            
    #         # Parametri koji se šalju kao @RequestParam (search, page, size)
    #         params = {
    #             "search": "",
    #             "page": 0,
    #             "size": 6
    #         }
            
    #         endpoint = f"/api/orders/customer/{customer_id}"
            
    #         with self.client.get(endpoint, params=params, headers=self.headers, catch_response=True) as response:
    #             if response.status_code == 200:
    #                 # Proveri da li je lista prazna (dobar način da vidiš da li query radi)
    #                 data = response.json()
    #                 if "content" in data and len(data["content"]) == 0:
    #                     print(f"Napomena: Korisnik {customer_id} nema porudžbina u bazi.")
    #                 response.success()
    #             else:
    #                 response.failure(f"Greška {response.status_code}: {response.text}")
    @task(2)
    def place_new_order(self):
        """ 
        Testira POST /api/shop/orders
        Putanja iz tvog ShopController-a.
        Kupuje se samo proizvod sa ID 1 ili 2.
        """
        if self.headers:
            # Kreiramo OrderRequestDTO strukturu
            payload = {
                "customerId": 7,        # MORA BITI customerId (C veliko)
                "companyId": 2000020,         # MORA BITI companyId (C veliko)
                "items": [
                    {
                        "productId": random.randint(4, 7),#1, # MORA BITI productId (I veliko)
                        
                        "quantity": 2
                    }
                ]
            }
            
            # Šaljemo na /api/shop/orders kako piše u tvom ShopController-u
            with self.client.post("/api/shop/orders", json=payload, headers=self.headers, catch_response=True) as response:
                if response.status_code == 200:
                    response.success()
                elif response.status_code == 400:
                    # Možda nema dovoljno zaliha, što je validan scenario, a ne greška servera
                    response.success()
                else:
                    response.failure(f"Kreiranje porudžbine neuspešno: {response.status_code}")

 