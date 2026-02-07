import json
import logging
import random
from locust import FastHttpUser, task, between

base_url = "http://10.59.162.118:80/api/v1"

class SectorCreationUser(FastHttpUser):
    """
    Load testing for sector creation endpoint
    Requires authentication as MANAGER or SUPER_MANAGER role
    """
    wait_time = between(1, 3)
    
    def on_start(self):
        """Login as MANAGER to get access token"""
        self.login_as_manager()
    
    def login_as_manager(self):
        """Authenticate and store access token"""
        manager_id = random.randint(1, 1000000)
        credentials = {
            "username": f"manager_{manager_id}",
            "password": "password123"
        }
        
        response = self.client.post(
            f"{base_url}/auth/login",
            json=credentials,
            catch_response=True
        )
        
        if response.status_code == 200:
            data = response.json()
            self.access_token = data.get("accessToken")
            logging.debug(f"Logged in as manager_{manager_id}")
        else:
            self.access_token = None
            logging.error(f"Failed to login: {response.status_code}")
    
    @task
    def create_sector(self):
        """Simulate sector creation"""
        if not self.access_token:
            self.login_as_manager()
        
        warehouse_id = random.randint(1, 40000)
        
        dto = {
            "name": f"Sector-{random.randint(1, 999999)}",
            "description": f"Automated test sector for warehouse {warehouse_id}",
            "temperatureSetpoint": round(random.uniform(-20.0, 25.0), 2)
        }
        
        headers = {
            "Authorization": f"Bearer {self.access_token}",
            "Content-Type": "application/json"
        }
        
        with self.client.post(
            f"{base_url}/warehouses/{warehouse_id}/sectors",
            json=dto,
            headers=headers,
            catch_response=True,
            name=f"{base_url}/warehouses/{{id}}/sectors"
        ) as response:
            if response.status_code == 201:
                try:
                    data = response.json()
                    if "id" in data:
                        response.success()
                        logging.debug(f"Sector created in warehouse {warehouse_id}")
                    else:
                        response.failure("Response missing warehouse id")
                except json.JSONDecodeError:
                    response.failure("Invalid JSON response")
            elif response.status_code == 401:
                # Token expired, re-login
                self.login_as_manager()
                response.success()
            elif response.status_code == 403:
                # Not authorized (not MANAGER role)
                response.success()
                logging.debug("403 Forbidden - not MANAGER role")
            elif response.status_code == 400:
                # Validation error
                response.success()
                logging.debug("400 Bad Request - validation error")
            elif response.status_code == 404:
                # Warehouse not found
                response.success()
                logging.debug(f"404 Not Found - warehouse {warehouse_id}")
            else:
                response.failure(f"Unexpected status code: {response.status_code}")



    # @task
    # def get_sector_status(self):
    #     sectorId = random.randint(1, 40200)
    #     self.client.get(f"{base_url}/sector-statuses/{sectorId}",
    #                     headers={"Authorization": f"Bearer {self.access_token}"},
    #                     name='get_sector_status',
    #                      timeout=60)


    # @task
    # def get_sector_location(self):
    #     sectorId = random.randint(1, 100000)
    #     self.client.get(f"{base_url}/sector-locations/{sectorId}",
    #                     headers={"Authorization": f"Bearer {self.access_token}"},
    #                     name='get_sector_location',
    #                      timeout=60)


     # @task
    # def get_temperature_stats(self):
    #     sector_id = random.choice(range(1, 40200))
        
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
    #     self.client.get(f"{base_url}/warehouses/temperature-stats/{sector_id}", params=params, headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #                     timeout=60, name="get_temperature_stats")
    # @task
    # def filter_warehouses(self):
    #     user_intent = random.choice([
    #         "browse", 
    #         "search_text", 
    #         "filter_country", 
    #         "filter_city", 
    #         "filter_location",
    #         "complex"
    #     ])
        
    #     # Base pagination and sorting params
    #     params = {
    #         "page": random.choice([0, 0, 0, 1, 2, 3]),
    #         "size": random.choice([5, 10, 20]),
    #         "sortBy": random.choice(["name", "country_name", "city_name"]),
    #         "sortDirection": random.choice(["asc", "desc"])
    #     }
        
    #     # Apply filters based on intent
    #     if user_intent == "search_text":
    #         # Simulate searching for warehouse names or addresses
    #         params["search"] = random.choice([
    #             "Warehouse", 
    #             "Central", 
    #             "Main", 
    #             "Distribution",
    #             "Storage",
    #             "A",
    #             "B"
    #         ])
        
    #     elif user_intent == "filter_country":
    #         # Pick 1 to 3 random countries
    #         # Replace with valid country IDs from your database
    #         count = random.randint(1, 3)
    #         params["countryIds"] = random.sample(range(1, 11), k=count)
        
    #     elif user_intent == "filter_city":
    #         # Pick 1 to 2 random cities
    #         # Replace with valid city IDs from your database
    #         count = random.randint(1, 2)
    #         params["cityIds"] = random.sample(range(1, 51), k=count)
        
    #     elif user_intent == "filter_location":
    #         # Filter by both country and city
    #         params["countryIds"] = [random.randint(1, 10)]
    #         params["cityIds"] = random.sample(range(1, 51), k=random.randint(1, 3))
        
    #     elif user_intent == "complex":
    #         # Complex search with multiple filters
    #         params["search"] = random.choice(["Warehouse", "Central"])
    #         params["countryIds"] = random.sample(range(1, 11), k=1)
    #         params["sortBy"] = "name"
    #         params["sortDirection"] = "asc"
        
    #     self.client.get(
    #         f"{base_url}/warehouses",
    #         params=params,
    #         headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #         timeout=60,
    #         name="/warehouses [FILTERED]"
    #     )