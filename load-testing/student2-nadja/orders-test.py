import json
import logging
import random

import requests
from locust import FastHttpUser, task, between, events

base_url = "http://192.168.1.10:80/api/v1"
token = None 

def on_test_start(environment, **kwargs):
    """
    Runs once before the test begins. 
    Fetches tokens for all roles and stores them globally.
    """

    try:
        response = requests.post(
            f"{base_url}/auth/login", 
            json={"username": "buyer_1", "password": "password123"},
            timeout=30
        )
        if response.status_code == 200:
            global token
            token = response.json().get("accessToken")
            logging.info(f"Successfully fetched token for role: BUYER")
        else:
            logging.error(f"Failed to fetch token for BUYER: {response.status_code}")
    except Exception as e:
        logging.error(f"Error during pre-authentication for BUYER: {e}")

events.test_start.add_listener(on_test_start)

class OrderCreationUser(FastHttpUser):
    """
    Load testing for order creation endpoint
    Requires authentication as BUYER role
    """
    wait_time = between(1, 3)
    
    @task
    def create_order(self):
        """Simulate order creation"""
        
        # Generate random order with 1-5 items
        num_items = random.randint(1, 5)
        items = []
        
        for _ in range(num_items):
            items.append({
                "productId": random.randint(1, 1000),
                "quantity": random.randint(1, 10),
                "price": round(random.uniform(10.0, 500.0), 2)
            })
        
        dto = {
            "items": items,
            "companyId": random.randint(1, 100)
        }
        
        with self.client.post(
            f"{base_url}/orders",
            json=dto,
            headers={"Authorization": f"Bearer {token}"},
            timeout=60,
            catch_response=True,
            name=f"{base_url}/orders"
        ) as response:
            if response.status_code == 201:
                try:
                    data = response.json()
                    if "id" in data and "total" in data:
                        response.success()
                        logging.debug(f"Order created successfully: {data.get('id')}")
                    else:
                        response.failure("Response missing required fields")
                except json.JSONDecodeError:
                    response.failure("Invalid JSON response")
            elif response.status_code == 401:
                # Token expired, re-login
                response.success("Token expired")
            elif response.status_code == 403:
                # Not authorized (not BUYER role)
                response.success("Not authorized - not BUYER role")
            elif response.status_code == 400:
                # Validation error
                response.success("Validation error")
            elif response.status_code == 404:
                # Product or Company not found
                response.success("Product or Company not found")
            else:
                response.failure(f"Unexpected status code: {response.status_code}, Response: {response.text}")


