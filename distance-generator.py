import multiprocessing
from datetime import datetime, timedelta, timezone
import random
import time
from influxdb_client import InfluxDBClient
from influxdb_client.client.write_api import WriteOptions

URL = "http://localhost:8086"
TOKEN = "my-super-secret-admin-token-123"
ORG = "my_org"
BUCKET = "vehicles"

def worker(vehicle_range):
    client = InfluxDBClient(url=URL, token=TOKEN, org=ORG, timeout=60000)
    
    write_api = client.write_api(write_options=WriteOptions(
        batch_size=5000,
        flush_interval=5000,
        retry_interval=10000,
        max_retries=5
    ))

    end_time = datetime.now(timezone.utc)
    start_time = end_time - timedelta(days=5*365)
    total_intervals = 5 * 365 * 144
    TIME_FACTOR = 60.0 / 10.0

    for v_id in vehicle_range:
        points = []
        current_time = start_time
        total_points = 0
        for _ in range(total_intervals):
            distance = (40.0 + random.random() * 70.0) * TIME_FACTOR
            timestamp_ns = int(current_time.timestamp() * 1e9)
            
            line = f"distance_stats,vehicle_id={v_id} distance={distance:.4f} {timestamp_ns}"
            points.append(line)
            
            current_time += timedelta(minutes=10)
        
            if len(points) >= 5000:
                write_api.write(bucket=BUCKET, record=points)
                total_points += len(points)
                points = []
        
        if points:
            total_points += len(points)
            write_api.write(bucket=BUCKET, record=points)
    
        print(f"Vehicle ID: {v_id} synchronized ({total_points} points).")

    write_api.close()
    client.close()

def main():
    total_vehicles = 100
    num_workers = min(multiprocessing.cpu_count(), 4)
    
    vehiclev_per_core = total_vehicles // num_workers
    ranges = []
    
    for i in range(num_workers):
        start = i * vehiclev_per_core + 1
        end = (i + 1) * vehiclev_per_core + 1 if i < num_workers - 1 else total_vehicles + 1
        ranges.append(range(start, end))

    print(f"Beginning import for {total_vehicles} unique vehicles on {num_workers} cores...")
    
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