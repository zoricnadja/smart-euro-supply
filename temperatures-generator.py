import multiprocessing
from datetime import datetime, timedelta
import random
import time
from influxdb_client import InfluxDBClient, Point, WritePrecision
from influxdb_client.client.write_api import WriteOptions

URL = "http://localhost:8086"
TOKEN = "my-super-secret-admin-token-123"
ORG = "my_org"
BUCKET = "warehouses"

def worker(warehouse_range):
    """ Function that runs on each CPU core """
    client = InfluxDBClient(url=URL, token=TOKEN, org=ORG)
    write_api = client.write_api(write_options=WriteOptions(
        batch_size=20000,
        flush_interval=10000,
        jitter_interval=2000,
        retry_interval=10000
    ))

    start_time = datetime.utcnow() - timedelta(days=2*365)
    total_intervals = 2 * 365 * 144

    for w_id in warehouse_range:
        for s_id in range(1, 4):
            points = []
            current_time = start_time
            base_temp = random.uniform(4.0, 12.0)
            
            for _ in range(total_intervals):
                temp_variation = random.uniform(-0.2, 0.2)
                
                point = f"temperature_reading,warehouse_id={w_id},sector_id=Sector_{w_id}_{s_id} value={base_temp + temp_variation} {int(current_time.timestamp() * 1e9)}"
                points.append(point)
                
                current_time += timedelta(minutes=10)
                
                if len(points) >= 10000:
                    write_api.write(bucket=BUCKET, record=points)
                    points = []
            
            if points:
                write_api.write(bucket=BUCKET, record=points)
        
        print(f"Process finished for warehouse: {w_id}")
    
    write_api.close()
    client.close()

def main():
    num_warehouses = 100
    num_cores = multiprocessing.cpu_count()
    
    warehouses_per_core = num_warehouses // num_cores
    ranges = []
    
    for i in range(num_cores):
        start = i * warehouses_per_core + 1
        end = (i + 1) * warehouses_per_core + 1 if i < num_cores - 1 else num_warehouses + 1
        ranges.append(range(start, end))

    print(f"Starting parallel write to {num_cores} cores...")
    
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
    print(f"Finished! Total time: {(time.time() - start_exec)/60:.2f} minutes.")