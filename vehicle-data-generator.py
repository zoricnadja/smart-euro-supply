import random
from datetime import datetime, timedelta

# Configuration
NUM_VEHICLES = 100
YEARS = 5
INTERVAL_MIN = 10
MEASUREMENT = "location_stats"
OUTPUT_FILE = "historical_distance_full_throttle.lp"

def generate_history():
    end_time = datetime.now()
    start_time = end_time - timedelta(days=365 * YEARS)
    
    print(f"Generating 24/7 historical data for {NUM_VEHICLES} vehicles...")

    with open(OUTPUT_FILE, "w", newline='\n') as f:
        current_step = start_time
        
        TIME_FACTOR = INTERVAL_MIN / 60.0
        
        while current_step < end_time:
            ts_ns = int(current_step.timestamp() * 1e9)
            
            for v_id in range(1, NUM_VEHICLES + 1):
                distance = (40.0 + random.random() * 70.0) * TIME_FACTOR
                
                f.write(f"{MEASUREMENT},vehicle_id={v_id} distance={distance:.4f} {ts_ns}\n")

            current_step += timedelta(minutes=INTERVAL_MIN)
            
            if current_step.month == 1 and current_step.day == 1 and current_step.hour == 0:
                print(f"Completed year: {current_step.year - 1}")

if __name__ == "__main__":
    start_proc = datetime.now()
    generate_history()
    end_proc = datetime.now()
    print(f"Finished in {end_proc - start_proc}")
    print(f"File '{OUTPUT_FILE}' is ready for InfluxDB import.")