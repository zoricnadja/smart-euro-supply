# SmartEuroSupply - Supply Chain Management System

A comprehensive supply chain management system with vehicle simulation, warehouse monitoring, and real-time data tracking.

## Technologies

This project uses the following technologies:

| Component | Technology | Description |
|-----------|------------|-------------|
| **Backend** | Spring Boot | RESTful API and business logic |
| **Frontend** | Angular | User interface |
| **Cache** | Redis | Data caching for improved performance |
| **Reverse Proxy** | Nginx | Static content serving and load balancing |
| **Persistors** | Go | Writing data from simulators and heartbeats |
| **Simulators** | Go | Vehicle and sensor simulation |
| **Relational DB** | PostgreSQL | Structured data storage |
| **Time-Series DB** | InfluxDB | Time-series data storage |

## Getting Started

### Prerequisites

- Docker and Docker Compose installed
- Python 3.x (for data generator scripts)
- Go 1.x (for running simulators)

### Basic Setup

1. **Clone the repository**
```bash
git clone <repository-url>
cd smarteurosupply
```

2. **Start Docker containers**
- Create file .env in folder smarteurosupply and add same variables from .env.example file.
```bash
docker compose up -d
```

This command will start all services:
- PostgreSQL
- InfluxDB
- Redis
- RabbitMQ
- Nginx
- Spring Boot backend
- Angular frontend

3. **Check container status**
```bash
docker compose ps
```

4. **Build Angular project**
```bash
cd frontend
ng build
```
- This wil start frontend on the localhost:80 

## Database Initialization

### PostgreSQL

#### Step 1: Copy SQL Script

Navigate to the project root folder:
```bash
docker cp data.sql db-smarteurosupply:/tmp/data.sql
```

#### Step 2: Execute SQL Script
```bash
docker exec -it db-smarteurosupply psql -U postgres -d db -f /tmp/data.sql
```

This script will populate the following tables:
- `vehicle_brand` and `vehicle_model` (20 brands, 60 models)
- `countries` and `cities` (37 European countries, 138 cities)
- `categories` (30 laptop product categories)
- `users` (3,000,000 users: 2M buyers, 1M managers)
- `company` (2,000,100 companies)
- `vehicle`, `vehicle_location`, `vehicle_status` (100,000 vehicles)
- `warehouses`, `sectors`, `temperature`, `sector_status` (40,000 warehouses)
- `factories`, `factory_status` (20,000 factories)
- `products`, `quantity` (10,000 products)

### InfluxDB

#### Bucket Initialization

**Important**: If the script doesn't execute automatically via Docker:

1. **VS Code fix**: Change line endings from CRLF to LF
   - Open file in VS Code
   - Bottom right corner → click "CRLF" → select "LF"
   
2. **Manual creation**: If automation fails, manually create the buckets from the script in influx folder

#### Generating Historical Data

Navigate to the scripts folder:
```bash
cd scripts 
```

**1. Generate temperature data:**
```bash
python temperatures-generator.py
```

Parameters:
- **Number of sectors**: 300
- **Period**: 2 years
- **Interval**: 10 minutes
- **Expected data points**: ~31.5 million measurements

**2. Generate distance data:**
```bash
python distance-generator.py
```

Parameters:
- **Number of vehicles**: 100,000
- **Period**: 5 years
- **Interval**: 10 minutes
- **Expected data points**: ~262.8 million measurements

**3. Generate production data**
```bash
python production-generator.py
```
Parameters:
- **Number of products**: 10,000
- **Period**: 4 years
- **Interval**: 12 hours
- **Expected data points**: ~29.2 million measurements



## Running Simulators

Simulators emulate vehicles and send data in real-time.

### Setup

1. **Navigate to simulator directory**
```bash
cd smarteurosupply/simulators/warehouse
```
or
```bash
cd smarteurosupply/simulators/vehicle
```
or
```bash
cd smarteurosupply/simulators/factory
```
2. **Start simulator**
```bash
$env:RABBITMQ_USER="guest"; $env:RABBITMQ_PASS="guest"; $env:RABBITMQ_HOST="192.168.1.10:5672"; go run main.go -id=1
$env:RABBITMQ_USER="guest"; $env:RABBITMQ_PASS="guest"; $env:RABBITMQ_HOST="192.168.1.10:5672"; go run main.go -id=2
```

## Supermanager credentials

Supermanager credentials are located in `backend/supermanager-credentials.txt`. You can use them to access the account.

## Team and Contribution
- Nadja Zoric SV35/2022
- Mijat Krivokapic SV41/2022
- Damjan Vincic SV58/2022

**Version**: 1.0.0  
**Date**: February 2026