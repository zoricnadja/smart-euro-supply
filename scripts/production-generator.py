import multiprocessing
import random
import time
from datetime import datetime, timedelta, timezone

from influxdb_client import InfluxDBClient
from influxdb_client.client.write_api import WriteOptions

URL = "http://localhost:8086"
TOKEN = "my-super-secret-admin-token-123"
ORG = "my_org"
BUCKET = "factories"

def worker(product_range):
    client = InfluxDBClient(url=URL, token=TOKEN, org=ORG, timeout=60000)
    
    write_api = client.write_api(write_options=WriteOptions(
        batch_size=5000,
        flush_interval=5000,
        retry_interval=10000,
        max_retries=5
    ))

    end_time = datetime.now(timezone.utc)
    start_time = end_time - timedelta(days=4*365)
    total_intervals = 4 * 365 * 2 

    for product_id in product_range:
        points = []
        current_time = start_time
        base_production = random.uniform(50.0, 150.0)
        factory_id = (product_id - 1) // 10 + 1
        
        for _ in range(total_intervals):
            production_variation = random.uniform(-10, 10)
            production_value = int(round(base_production + production_variation))
            timestamp_ns = int(current_time.timestamp() * 1e9)
            
            line = f"factory_stats,factory_id={factory_id},product_id={product_id} quantity={production_value} {timestamp_ns}"
            
            points.append(line)
            current_time += timedelta(hours=12)
            
            if len(points) >= 5000:
                write_api.write(bucket=BUCKET, record=points)
                points = []
        
        if points:
            write_api.write(bucket=BUCKET, record=points)
        
        print(f"Product ID: {product_id} synchronized ({len(points)} points).")

    # try:
    #     write_api.flush()
    # except Exception as e:
    #     print(f"Error during final flush: {e}")
    
    write_api.close()
    client.close()

def main():
    total_products = 10_000
    num_workers = min(multiprocessing.cpu_count(), 4)
    
    factories_per_core = total_products // num_workers
    ranges = []
    
    for i in range(num_workers):
        start = i * factories_per_core + 1
        end = (i + 1) * factories_per_core + 1 if i < num_workers - 1 else total_products + 1
        ranges.append(range(start, end))

    print(f"Beginning import for {total_products} unique factories on {num_workers} cores...")
    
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
