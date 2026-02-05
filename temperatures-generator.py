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

def worker(sector_range):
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

    for s_id in sector_range:
        points = []
        current_time = start_time
        base_temp = random.uniform(2.0, 8.0)
        
        for _ in range(total_intervals):
            temp_variation = random.uniform(-0.5, 0.5)
            val = round(base_temp + temp_variation, 2)
            timestamp_ns = int(current_time.timestamp() * 1e9)
            
            line = f"temperature_stats,sector_id={s_id} temperature={val} {timestamp_ns}"
            
            points.append(line)
            current_time += timedelta(minutes=10)
            
            if len(points) >= 5000:
                write_api.write(bucket=BUCKET, record=points)
                points = []
        
        if points:
            write_api.write(bucket=BUCKET, record=points)
        
        print(f"Sector ID: {s_id} synchronized (105.120 points).")

    write_api.close()
    client.close()

def main():
    total_sectors = 300
    num_workers = min(multiprocessing.cpu_count(), 4)
    
    sectors_per_core = total_sectors // num_workers
    ranges = []
    
    for i in range(num_workers):
        start = i * sectors_per_core + 1
        end = (i + 1) * sectors_per_core + 1 if i < num_workers - 1 else total_sectors + 1
        ranges.append(range(start, end))

    print(f"Beginning import for {total_sectors} unique sectors on {num_workers} cores...")
    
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
    print(f"\n Finished!")
    print(f"Total time: {duration:.2f} minutes.")
    print(f"Expected InfluxDB points: {300 * 105120}")