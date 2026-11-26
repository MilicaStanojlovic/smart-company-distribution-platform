import random
import io
import string
from locust import HttpUser, task, between

class FleetManagementUser(HttpUser):
    wait_time = between(1, 5)
    company_ids = list(range(914532, 915531 + 1))
    auth_headers = {}

    def on_start(self):
        login_data = {
            "email": "jovan.jovanovic@example.com", 
            "password": "eo123"
        }
        
        with self.client.post("/api/auth/login", json=login_data, catch_response=True) as response:
            if response.status_code == 200:
                token = response.json().get("jwt") 
                
                if token:
                    self.auth_headers = {
                        "Authorization": f"Bearer {token}",
                        "Accept": "application/json"
                    }
                else:
                    response.failure("Login uspesan, ali polje 'jwt' nedostaje u odgovoru")
            else:
                response.failure(f"Login failed: {response.status_code}")

    # @task(5)
    # def search_vehicles(self):
    #     if self.auth_headers:
    #         self.client.get(
    #             "/api/vehicles?page=0&size=10&query=BG", 
    #             headers=self.auth_headers, 
    #             name="/api/vehicles (Search)"
    #         )
    #     else:
    #         print("Preskačem search_vehicles jer korisnik nije ulogovan.")

    def generate_random_plate(self):
        brojevi = "".join(random.choices(string.digits, k=3))
        slova = "".join(random.choices(string.ascii_uppercase, k=2))
        return f"NS-{brojevi}-{slova}"

    # 2. POST /api/vehicles (Multipart) -
    # @task(1)
    # def create_vehicle(self):

    #     plate = self.generate_random_plate()
        
    #     image_content = b"fake-image-content"
    #     files = {
    #         'image': ('test_image.jpg', io.BytesIO(image_content), 'image/jpeg')
    #     }
        
    #     data = {
    #         'licensePlate': plate,
    #         'modelId': '1',       
    #         'maxWeight': '3500',
    #         'currentLatitude': '45.2671',
    #         'currentLongitude': '19.8335',
    #         'vehicleStatus': 'ACTIVE'
    #     }
        
    #     with self.client.post(
    #         "/api/vehicles", 
    #         data=data, 
    #         files=files, 
    #         headers=self.auth_headers, 
    #         catch_response=True,
    #         name="/api/vehicles (POST Multipart)"
    #     ) as response:
    #         if response.status_code in [200, 201]:
    #             response.success()
    #         else:
    #             response.failure(f"Greška {response.status_code}: {response.text}")


    # 3. GET /api/companies (Paging) - Osnovni pregled
    # @task(3)
    # def get_all_companies(self):
    #     self.client.get("/api/companies?page=0&size=10", headers=self.auth_headers, name="/api/companies (List)")

    # 4. POST /api/companies (Multipart) - Registracija firme
    # @task(1)
    # def register_company(self):
    #     data = {
    #         'name': f'Test Company {random.randint(1, 1000)}',
    #         'pib': str(random.randint(100000000, 999999999)),
    #         'address': 'Novi Sad, Serbia'
    #     }
    #     self.client.post("/api/companies", data=data, headers=self.auth_headers, name="/api/companies (POST Multipart)")

    # # 5. GET /api/locations - Vraća sve lokacije (potencijalno usko grlo)
    # @task(2)
    # def get_locations(self):
    #     self.client.get("/api/locations", headers=self.auth_headers, name="/api/locations (All)")

    # # 6. PUT /api/vehicles/{id} - Ažuriranje vozila
    # @task(2)
    # def update_vehicle(self):
    #     v_id = random.randint(13, 112)
    #     data = {
    #         'maxWeight': str(random.randint(2000, 3000)) 
    #     }
        
    #     dummy_files = {'dummy': ('', '', 'application/octet-stream')}
        
    #     self.client.put(
    #         f"/api/vehicles/{v_id}", 
    #         data=data, 
    #         files=dummy_files,  # Ovo je ključna promena!
    #         headers=self.auth_headers, 
    #         name="/api/vehicles/[id] (Update)"
    #     )

    # # 7. GET /api/vehicles/{id} - Detalji vozila (čest poziv)
    # @task(5)
    # def get_vehicle_details(self):
    #     v_id = random.randint(13, 112)
    #     self.client.get(f"/api/vehicles/{v_id}", headers=self.auth_headers, name="/api/vehicles/[id] (Details)")

    # # 8. GET /api/companies/pending - Admin filter
    # @task(1)
    # def get_pending_companies(self):
    #     self.client.get("/api/companies/pending", headers=self.auth_headers, name="/api/companies/pending")

    # # 9. GET /api/companies/my-companies/{ownerId} - Filter po vlasniku
    # @task(2)
    # def get_owner_companies(self):
    #     owner_id = 1 # Pretpostavka da korisnik sa ID 1 ima firme
    #     self.client.get(f"/api/companies/my-companies/{owner_id}", headers=self.auth_headers, name="/api/companies/my-companies/[ownerId]")

    # # 10. PUT /api/companies/{id}/approve - Promena statusa
    # @task(1)
    # def approve_company(self):

    #     c_id = random.choice(self.company_ids)
        
    #     url = f"/api/companies/{c_id}/approve"
        
    #     with self.client.put(url, headers=self.auth_headers, catch_response=True) as response:
    #         if response.status_code == 200:
    #             response.success()
    #         else:
    #             response.failure(f"Greška {response.status_code} na URL-u: {url}")