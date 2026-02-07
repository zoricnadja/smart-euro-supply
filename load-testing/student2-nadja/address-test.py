import json
import logging
import random
import string
from locust import FastHttpUser, HttpUser, task, between, events
from pytz import timezone
import requests
from datetime import datetime, timedelta, timezone

TOKEN_POOL = {}
base_url = "http://192.168.1.10:80/api/v1"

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

events.test_start.add_listener(on_test_start)

# class GetCountriesUser(FastHttpUser):
#     """Test GET /addresses/countries endpoint"""
#     wait_time = between(1, 5)
#     role = "MANAGER"
    
    # @task
    # def get_countries(self):
    #     self.client.get(
    #         f"{base_url}/address/countries",
    #         headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
    #         timeout=60
    #     )


# class GetCitiesByCountryUser(FastHttpUser):
#     """Test GET /address/cities?countryId={id} endpoint"""
#     wait_time = between(1, 5)
#     role = "MANAGER"
    
#     @task
#     def get_cities_by_country(self):
#         country_id = random.randint(1, 37)
        
#         self.client.get(
#             f"{base_url}/address/cities?countryId={country_id}",
#             headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
#             timeout=60,
#             name=f"/address/cities?countryId={country_id}"
#         )


class GetFilterDataUser(FastHttpUser):
    """Test GET /address/filter endpoint"""
    wait_time = between(1, 5)
    role = "MANAGER"
    
    @task
    def get_filter_data(self):
        self.client.get(
            f"{base_url}/address/filter",
            headers={"Authorization": f"Bearer {TOKEN_POOL.get(self.role)}"},
            timeout=60,
            name="/address/filter"
        )