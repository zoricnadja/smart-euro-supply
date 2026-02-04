#!/bin/bash

if ! command -v jq &> /dev/null
then
    echo "Error: 'jq' is not installed (sudo apt install jq)."
    exit
fi

WAREHOUSE_IDS=$(jq '.warehouses[].warehouse_id' config.json)

echo "Starting warehose simulators..."

for id in $WAREHOUSE_IDS
do
    echo "Starting simulator for warehose id: $id"
    go run main.go -warehouse $id &
done

echo "All instances are running. Use 'pkill -f main.go' to shut them down."
wait