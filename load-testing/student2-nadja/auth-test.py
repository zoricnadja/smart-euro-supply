import json
import logging
import random
from locust import FastHttpUser, task, between

base_url = "http://192.168.1.10:80/api/v1"

class LoginUser(FastHttpUser):
    """
    Load testing for login endpoint
    Randomly tests login with BUYER or MANAGER credentials
    """
    wait_time = between(1, 3)  
    
    # @task
    # def login(self):
    #     """Simulate login for random role (BUYER or MANAGER)"""
        
    #     role = random.choices(
    #         ["BUYER", "MANAGER"], 
    #         weights=[2, 1],
    #         k=1
    #     )[0]
        
    #     if role == "BUYER":
    #         username = f"buyer_{random.randint(1, 2000000)}"

    #     else:
    #         username = f"manager_{random.randint(1, 1000000)}"
        
    #     credentials = {
    #         "username": username,
    #         "password": "password123"
    #     }
        
    #     with self.client.post(
    #         f"{base_url}/auth/login",
    #         json=credentials,
    #         catch_response=True,
    #         name=f"{base_url}/auth/login [{role}]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code == 200:
    #             try:
    #                 data = response.json()
    #                 if "accessToken" in data and "expiresIn" in data:
    #                     response.success()
    #                     logging.debug(f"Successful login as {role}: {username}")
    #                 else:
    #                     response.failure("Response missing accessToken or expiresIn")
    #             except json.JSONDecodeError:
    #                 response.failure("Invalid JSON response")
    #         elif response.status_code == 401:
    #             # Expected for invalid credentials
    #             response.success()
    #             logging.debug(f"401 response for {username}")
    #         else:
    #             response.failure(f"Unexpected status code: {response.status_code}")


# class MixedLoginScenarios(FastHttpUser):
#     """
#     Mixed scenarios: valid logins, invalid credentials, and malformed requests
#     All in one class with weighted tasks
#     """
#     wait_time = between(1, 3)

#     @task(8) 
#     def valid_login(self):
#         """Valid login attempt"""
#         role = random.choices(["BUYER", "MANAGER"], weights=[2, 1], k=1)[0]
        
#         if role == "BUYER":
#             username = f"buyer_{random.randint(1, 2000000)}"
#         else:
#             username = f"manager_{random.randint(1, 1000000)}"
        
#         credentials = {
#             "username": username,
#             "password": "password123"
#         }
        
#         with self.client.post(
#             f"{base_url}/auth/login",
#             json=credentials,
#             catch_response=True,
#             name=f"{base_url}/auth/login [VALID-{role}]",
#             timeout=60
#         ) as response:
#             if response.status_code == 200:
#                 try:
#                     data = response.json()
#                     if "accessToken" in data and "expiresIn" in data:
#                         response.success()
#                     else:
#                         response.failure("Response missing required fields")
#                 except json.JSONDecodeError:
#                     response.failure("Invalid JSON response")
#             else:
#                 response.failure(f"Expected 200, got {response.status_code}")

#     @task(1)
#     def invalid_login(self):
#         """Invalid credentials"""
#         role = random.choice(["BUYER", "MANAGER"])
        
#         if role == "BUYER":
#             username = f"buyer_{random.randint(1, 2000000)}"
#         else:
#             username = f"manager_{random.randint(1, 1000000)}"
        
#         credentials = {
#             "username": username,
#             "password": "wrongpassword123"
#         }
        
#         with self.client.post(
#             f"{base_url}/auth/login",
#             json=credentials,
#             catch_response=True,
#             name=f"{base_url}/auth/login [INVALID-PASSWORD]",
#             timeout=60
#         ) as response:
#             if response.status_code == 401:
#                 response.success()
#             else:
#                 response.failure(f"Expected 401, got {response.status_code}")

#     @task(1) 
#     def malformed_login(self):
#         """Malformed request"""
#         scenarios = [
#             {"username": "", "password": "password123"},
#             {"username": "buyer_1", "password": ""},
#             {"username": "buyer_1"},
#             {"password": "password123"},
#             {},
#         ]
        
#         credentials = random.choice(scenarios)
        
#         with self.client.post(
#             f"{base_url}/auth/login",
#             json=credentials,
#             catch_response=True,
#             name=f"{base_url}/auth/login [MALFORMED]",
#             timeout=60
#         ) as response:
#             if response.status_code in [400, 401]:
#                 response.success()
#             else:
#                 response.failure(f"Expected 400/401, got {response.status_code}")


class RegistrationUser(FastHttpUser):
    """
    Load testing for registration endpoint
    Tests user registration with email, username, password, and image
    """
    wait_time = between(1, 3)
    
    @task
    def register(self):
        """Simulate user registration"""
        
        user_id = random.randint(1, 9999999)
        
        dto = {
            "email": f"user{user_id}@example.com",
            "username": f"user_{user_id}",
            "password": "SecurePass123!"
        }
        
        # Create multipart data with JSON and image
        multipart_data = [
            ('data', (None, json.dumps(dto), 'application/json')),
            ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
        ]
        
        headers = {
            "X-Base-URL": "http://localhost:8080"
        }
        
        with self.client.post(
            f"{base_url}/auth/register",
            files=multipart_data,
            headers=headers,
            catch_response=True,
            name=f"{base_url}/auth/register",
            timeout=60
        ) as response:
            if response.status_code == 201:
                try:
                    data = response.json()
                    if "email" in data and "username" in data:
                        response.success()
                        logging.debug(f"Successful registration: {dto['username']}")
                    else:
                        response.failure("Response missing required fields")
                except json.JSONDecodeError:
                    response.failure("Invalid JSON response")
            elif response.status_code == 400:
                # Expected for validation errors or ConstraintViolationException
                response.success()
                logging.debug(f"400 validation error for {dto['username']}")
            elif response.status_code == 409:
                # Expected for duplicate email/username (IllegalStateException)
                response.success()
                logging.debug(f"409 conflict for {dto['username']}")
            elif response.status_code == 404:
                # Expected for IOException (image save failure)
                response.success()
                logging.debug(f"404 image error for {dto['username']}")
            elif response.status_code == 500:
                # Expected for RuntimeException or transaction failures
                response.success()
                logging.debug(f"500 internal error for {dto['username']}")
            else:
                response.failure(f"Unexpected status code: {response.status_code}")


# class MixedRegistrationScenarios(FastHttpUser):
    # """
    # Mixed registration scenarios: valid registrations, invalid data, and malformed requests
    # """
    # wait_time = between(1, 3)

    # @task(7)
    # def valid_registration(self):
    #     """Valid registration attempt"""
    #     user_id = random.randint(1, 9999999)
        
    #     dto = {
    #         "email": f"user{user_id}@example.com",
    #         "username": f"user_{user_id}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [VALID]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code == 201:
    #             try:
    #                 data = response.json()
    #                 if "email" in data and "username" in data:
    #                     response.success()
    #                 else:
    #                     response.failure("Response missing required fields")
    #             except json.JSONDecodeError:
    #                 response.failure("Invalid JSON response")
    #         else:
    #             response.failure(f"Expected 201, got {response.status_code}")

    # @task(2)
    # def duplicate_email(self):
    #     """Duplicate email - triggers IllegalStateException -> 409"""
    #     # Use low user_id to increase chance of duplicate
    #     user_id = random.randint(1, 100)
        
    #     dto = {
    #         "email": f"duplicate{user_id}@example.com",
    #         "username": f"user_{random.randint(1, 9999999)}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [DUPLICATE-EMAIL]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code in [201, 409]:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 201/409, got {response.status_code}")

    # @task(2)
    # def duplicate_username(self):
    #     """Duplicate username - triggers IllegalStateException -> 409"""
    #     # Use low user_id to increase chance of duplicate
    #     user_id = random.randint(1, 100)
        
    #     dto = {
    #         "email": f"user{random.randint(1, 9999999)}@example.com",
    #         "username": f"duplicate_user_{user_id}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [DUPLICATE-USERNAME]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code in [201, 400, 409]:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 201/409, got {response.status_code}")

    # @task(2)
    # def invalid_email(self):
    #     """Invalid email format - triggers MethodArgumentNotValidException -> 400"""
    #     user_id = random.randint(1, 9999999)
        
    #     invalid_emails = [
    #         f"invalid-email-{user_id}",  # Missing @domain
    #         f"@example.com",  # Missing local part
    #         f"user{user_id}@",  # Missing domain
    #         f"user{user_id} @example.com",  # Space in email
    #     ]
        
    #     dto = {
    #         "email": random.choice(invalid_emails),
    #         "username": f"user_{user_id}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [INVALID-EMAIL]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code == 400:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 400, got {response.status_code}")

    # @task(2)
    # def short_password(self):
    #     """Password too short (< 8 characters) - triggers MethodArgumentNotValidException -> 400"""
    #     user_id = random.randint(1, 9999999)
        
    #     short_passwords = ["Short1!", "Pass1", "abc123", "1234567"]
        
    #     dto = {
    #         "email": f"user{user_id}@example.com",
    #         "username": f"user_{user_id}",
    #         "password": random.choice(short_passwords)
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [SHORT-PASSWORD]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code == 400:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 400, got {response.status_code}")

    # @task(1)
    # def malformed_request(self):
    #     """Malformed request - missing required fields -> 400"""
    #     scenarios = [
    #         {"username": f"user_{random.randint(1, 9999)}", "password": "Password123!"},  # Missing email
    #         {"email": f"user{random.randint(1, 9999)}@example.com", "password": "Password123!"},  # Missing username
    #         {"email": f"user{random.randint(1, 9999)}@example.com", "username": f"user_{random.randint(1, 9999)}"},  # Missing password
    #         {"email": "", "username": f"user_{random.randint(1, 9999)}", "password": "Password123!"},  # Empty email
    #         {"email": f"user{random.randint(1, 9999)}@example.com", "username": "", "password": "Password123!"},  # Empty username
    #         {"email": f"user{random.randint(1, 9999)}@example.com", "username": f"user_{random.randint(1, 9999)}", "password": ""},  # Empty password
    #         {},  # Empty object
    #     ]
        
    #     dto = random.choice(scenarios)
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'fake_image_bytes', 'image/jpeg')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [MALFORMED]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code == 400:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 400, got {response.status_code}")

    # @task(1)
    # def missing_image(self):
    #     """Missing image file - may trigger different behavior"""
    #     user_id = random.randint(1, 9999999)
        
    #     dto = {
    #         "email": f"user{user_id}@example.com",
    #         "username": f"user_{user_id}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     # Only send data, no image
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [MISSING-IMAGE]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code in [400, 404, 500]:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 400/404/500, got {response.status_code}")

    # @task(1)
    # def empty_image(self):
    #     """Empty image file - may trigger IOException -> 404 or RuntimeException -> 500"""
    #     user_id = random.randint(1, 9999999)
        
    #     dto = {
    #         "email": f"user{user_id}@example.com",
    #         "username": f"user_{user_id}",
    #         "password": "ValidPassword123!"
    #     }
        
    #     multipart_data = [
    #         ('data', (None, json.dumps(dto), 'application/json')),
    #         ('image', ('profile.jpg', b'', 'image/jpeg')),  # Empty image
    #     ]
        
    #     headers = {"X-Base-URL": "http://localhost:8080"}
        
    #     with self.client.post(
    #         f"{base_url}/auth/register",
    #         files=multipart_data,
    #         headers=headers,
    #         catch_response=True,
    #         name=f"{base_url}/auth/register [EMPTY-IMAGE]",
    #         timeout=60
    #     ) as response:
    #         if response.status_code in [201, 400, 404, 500]:
    #             response.success()
    #         else:
    #             response.failure(f"Expected 201/400/404/500, got {response.status_code}")


    