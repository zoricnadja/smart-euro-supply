import json
import logging
import random
import string
from urllib import response
from locust import FastHttpUser, HttpUser, task, between, events
from pytz import timezone
import requests
from datetime import datetime, timedelta, timezone

TOKEN_POOL = {}

base_url = "http://192.168.1.10:80/api/v1"

buyer_tokens = []

def on_test_start(environment, **kwargs):
    """
    Runs once before the test begins. 
    Fetches tokens for all roles and stores them globally.
    """
    roles = {
        "BUYER": {"username": "buyer_1", "password": "password123"},
        "MANAGER": {"username": "manager_1", "password": "password123"},
    }
    
    for role, credentials in roles.items():
        try:
            response = requests.post(
                f"{base_url}/auth/login", 
                json=credentials,
                timeout=30
            )
            if response.status_code == 200:
                TOKEN_POOL[role] = response.json().get("accessToken")
                logging.info(f"Successfully fetched token for role: {role}")
            else:
                logging.error(f"Failed to fetch token for {role}: {response.status_code}")
        except Exception as e:
            logging.error(f"Error during pre-authentication for {role}: {e}")

    buyers = [{"username": "buyer_1", "password": "password123"},
              {"username": "buyer_2", "password": "password123"},
              {"username": "buyer_3", "password": "password123"}]

    
    for buyer in buyers:
        try:
            response = requests.post(
                f"{base_url}/auth/login", 
                json=buyer,
                timeout=30
            )
            if response.status_code == 200:
                token = response.json().get("accessToken")
                buyer_tokens.append(token)
                logging.info(f"Successfully fetched token for buyer: {buyer['username']}")
            else:
                logging.error(f"Failed to fetch token for {buyer['username']}: {response.status_code}")
        except Exception as e:
            logging.error(f"Error during pre-authentication for {buyer['username']}: {e}")

events.test_start.add_listener(on_test_start)

# class BuyerUser(FastHttpUser):
#     wait_time = between(1, 5)
#     role = "BUYER"

    # @task
    # def get_companies_list(self):
    #     page_number = random.choice([0, 0, 0, 1, 1, 2, 3, 10])
    #     buyer_tokens.append(TOKEN_POOL.get('MANAGER')) 
    #     token = random.choice(buyer_tokens)

    #     pending_status = random.choice(["true", "false", None])

    #     query_params = {
    #         "page": page_number,
    #         "size": 5,         
    #     }

    #     if pending_status != None:
    #         query_params["pending"] = pending_status

    #     self.client.get(f"{base_url}/companies", params=query_params, timeout=60, headers={"Authorization": f"Bearer {token}"})


    # @task
    # def create_company(self):
    #     dto = {
    #         "name": f"Locust Company {random.randint(1, 99999)}",
    #         "address": f"Test Address {random.randint(1, 100)}",
    #         "cityId": random.choice(range(1,139)),
            
    #         "longitude": round(random.uniform(-180.0, 180.0), 4),
    #         "latitude": round(random.uniform(-90.0, 90.0), 4)
    #     }

    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('images', ('logo.jpg', b'fake_image_bytes', 'image/jpeg')),
    #         ('proof', ('permit.pdf', b'fake_pdf_bytes', 'application/pdf')),
    #     ]

    #     self.client.post(f"{base_url}/companies", files=multipart_data, timeout=60, headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"})

class ManagerUser(FastHttpUser):
    wait_time = between(1, 5)
    role = "MANAGER"

    # def on_start(self):
    #     token = TOKEN_POOL.get(self.role)
    #     if token:
    #         self.client.headers.update({"Authorization": f"Bearer {token}"})
    #     else:
    #         logging.error(f"No token found for role {self.role}")

        # @task
        # def get_brands(self):
        #     self.client.get(f"{base_url}/vehicles/brands",
        #                     headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
        #                     timeout=60)

    # @task
    # def get_models(self):
    #     brandId = random.randint(1, 20)
    #     self.client.get(f"{base_url}/vehicles/models/{brandId}",
    #                     headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     timeout=60)


    # @task
    # def get_vehicle(self):
    #     vehicleId = random.randint(1, 100001)
    #     self.client.get(f"{base_url}/vehicles/{vehicleId}",
    #                     headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                      timeout=60)

    @task
    def warehouse(self):
        warehouseId = random.randint(1, 40000)
        print(TOKEN_POOL.get(self.role))
        with self.client.get(f"{base_url}/warehouses/{warehouseId}",
                        headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
                         timeout=60,
                         name="/warehouses[id]",
                         catch_response=True) as response:
            if response.status_code != 200:
                response.failure(f"Unexpected status code {response.status_code} for  {response.text} {TOKEN_POOL.get(self.role)}")

    # # @task
    # def get_vehicle_location(self):
    #     vehicleId = random.randint(1, 100000)
    #     self.client.get(f"{base_url}/vehicle-locations/{vehicleId}",
    #                     headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     name='get_vehicle_location',
    #                      timeout=60)
    
    # @task
    # def get_vehicle_status(self):
    #     vehicleId = random.randint(1, 100000)
    #     with self.client.get(f"{base_url}/vehicle-statuses/{vehicleId}",
    #                     headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     name='get_vehicle_status',
    #                     catch_response=True,
    #                      timeout=60) as response:
            
    #         if response.status_code != 200:
    #             response.failure(f"Unexpected status code {response.status_code} for  {response.text}")

    # @task
    # def create_vehicle(self):

    #     # 1. Generate Random Data
    #     license_plate = f"TEST-{random.randint(100, 999)}"

    #     dto = {
    #         "licensePlate": license_plate,
    #         "weightLimit": round(random.uniform(1000.0, 50000.0), 2),
    #         "modelId": random.choice(range(1, 61)),
    #     }

    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
            
    #         ('images', ('front.jpg', b'fake_img_1', 'image/jpeg')),
    #         ('images', ('side.jpg', b'fake_img_2', 'image/jpeg')),
    #     ]


    #     headers = {"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"}

    #     self.client.post(
    #         "/api/v1/vehicles", 
    #         files=multipart_data, 
    #         headers=headers,
    #         timeout=60
    #     )

    # @task
    # def filter_vehicles(self):
    #     user_intent = random.choice(["browse", "search_text", "filter_brand", "filter_weight", "complex"])

    #     params = {
    #         "page": random.choice([0, 0, 0, 1, 2, 5]),
    #         "size": 5,
    #         "sortBy": random.choice(["licensePlate", "weightLimit", "id"]),
    #         "sortDirection": random.choice(["asc", "desc"])
    #     }

    #     # 3. Apply Filters based on Intent
    #     if user_intent == "search_text":
    #         # Simulate searching for license plate prefixes or common terms
    #         params["search"] = random.choice(["TEST", "BG", "NS", "TRUCK", "123"])

    #     elif user_intent == "filter_brand":
    #         # Pick 1 to 3 random brands
    #         # requests handles lists automatically: ?brandIds=1&brandIds=5
    #         count = random.randint(1, 3)
    #         params["brandIds"] = random.sample(range(1, 21), k=count)

    #     elif user_intent == "filter_weight":
    #         # Valid logic: min must be less than max
    #         base_weight = random.randint(2000, 20000)
    #         params["minWeightLimit"] = base_weight
    #         params["maxWeightLimit"] = base_weight + 5000

    #     elif user_intent == "complex":
    #         params["brandIds"] = random.sample(range(1, 21), k=1)
    #         params["minWeightLimit"] = 5000
    #         params["sortDirection"] = "desc"
    #         params["sortBy"] = "weightLimit"

    #     elif user_intent == "browse":
    #         params["page"] = random.randint(1, 20000)

    #     self.client.get(f"{base_url}/vehicles", params=params,headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     timeout=60)

    # @task
    # def get_distance_stats(self):
    #     vehicle_id = random.choice(range(1, 100))
        
    #     # 1. Decide: Predefined Range vs. Custom Range?
    #     # Let's say 80% of users click the buttons (7d, 30d, etc), 20% use custom dates.
    #     range_type = random.choices(["predefined", "custom"], weights=[8, 2], k=1)[0]
        
    #     now = datetime.now(timezone.utc)
    #     date_from = None
    #     date_to = now 

    #     if range_type == "predefined":
    #         # Simulate clicking one of the frontend buttons
    #         option = random.choice(["7d", "30d", "3m", "6m", "12m"])
            
    #         if option == "7d":
    #             date_from = now - timedelta(days=7)
    #         elif option == "30d":
    #             date_from = now - timedelta(days=30)
    #         elif option == "3m":
    #             date_from = now - timedelta(days=90)
    #         elif option == "6m":
    #             date_from = now - timedelta(days=180)
    #         elif option == "12m":
    #             date_from = now - timedelta(days=365)

    #     else:
    #         # CUSTOM RANGE Logic:
    #         # Generate a random start date within the last year
    #         days_ago = random.randint(2, 365)
    #         date_from = now - timedelta(days=days_ago)
            
    #         # Generate a random end date that is AFTER start date but BEFORE now
    #         # We ensure the range is at least 1 day long
    #         max_duration = days_ago - 1 
    #         if max_duration < 1: 
    #             max_duration = 0 # Handle edge case if start was today
            
    #         duration = random.randint(1, max_duration)
    #         date_to = date_from + timedelta(days=duration)

    #     params = {
    #         "from": date_from.isoformat(timespec='seconds'),
    #         "to": date_to.isoformat(timespec='seconds')
    #     }

    #     # 3. Send Request
    #     self.client.get(f"{base_url}/vehicles/{vehicle_id}/distance-stats", params=params, headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     timeout=60, name="get_distance_stats")
