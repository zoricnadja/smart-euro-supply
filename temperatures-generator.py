import multiprocessing
from datetime import datetime, timedelta, timezone
import random
import time
from influxdb_client import InfluxDBClient
from influxdb_client.client.write_api import WriteOptions

URL = "http://localhost:8086"
TOKEN = "my-super-secret-admin-token-123"
ORG = "my_org"
BUCKET = "warehouses"

def worker(warehouse_range):
    client = InfluxDBClient(url=URL, token=TOKEN, org=ORG, timeout=60000)
    
    write_api = client.write_api(write_options=WriteOptions(
        batch_size=5000,
        flush_interval=5000,
        retry_interval=10000,
        max_retries=5
    ))

    end_time = datetime.now(timezone.utc)
    start_time = end_time - timedelta(days=2*365)
    total_intervals = 2 * 365 * 144 

    for w_id in warehouse_range:
        num_sectors = 3 if w_id <= 100 else 1
        
        for s_id in range(1, num_sectors + 1):
            points = []
            current_time = start_time
            base_temp = random.uniform(2.0, 8.0)
            sector_points_count = 0
            
            for _ in range(total_intervals):
                temp_variation = random.uniform(-0.5, 0.5)
                val = round(base_temp + temp_variation, 2)
                
                timestamp_ns = int(current_time.timestamp() * 1e9)
                
                line = f"temperature_reading,warehouse_id={w_id},sector_id=Sector_{w_id}_{s_id} value={val} {timestamp_ns}"
                points.append(line)
                
                current_time += timedelta(minutes=10)
                
                if len(points) >= 5000:
                    write_api.write(bucket=BUCKET, record=points)
                    sector_points_count += len(points)
                    points = []
            
            if points:
                write_api.write(bucket=BUCKET, record=points)
                sector_points_count += len(points)
            
            print(f"Warehouse {w_id}, Sector {s_id} finished. Written: {sector_points_count} points.")

        print(f"--- PROCESS FINISHED FOR WAREHOUSE: {w_id} ---")

    write_api.close()
    client.close()

def main():
    num_warehouses = 100
    num_workers = min(multiprocessing.cpu_count(), 4)
    
    warehouses_per_core = num_warehouses // num_workers
    ranges = []
    
    for i in range(num_workers):
        start = i * warehouses_per_core + 1
        end = (i + 1) * warehouses_per_core + 1 if i < num_workers - 1 else num_warehouses + 1
        ranges.append(range(start, end))

    print(f"Starting parallel write: {num_warehouses} warehouses distributed across {num_workers} processes...")
    
    processes = []
    for r in ranges:
        p = multiprocessing.Process(target=worker, args=(r,))
        processes.append(p)
        p.start()

    for p in processes:
        p.join()

if __name__ == "__main__":
    start_exec = time.time()
    main()
    duration = (time.time() - start_exec) / 60
    print(f"\nEverything is finished! Total time: {duration:.2f} minutes.")
    print(f"Expected number of points in InfluxDB: {100 * 3 * 105120}")