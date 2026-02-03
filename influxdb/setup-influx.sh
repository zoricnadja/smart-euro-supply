#!/bin/sh

set -e

influx bucket create -n vehicles -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"
influx bucket create -n warehouses -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"
influx bucket create -n factories -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"

influx bucket create -n factory_healthcheck -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"
influx bucket create -n vehicle_healthcheck -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"
influx bucket create -n sector_healthcheck -o "$DOCKER_INFLUXDB_INIT_ORG" -t "$DOCKER_INFLUXDB_INIT_ADMIN_TOKEN"

echo "Buckets created: vehicles, warehouses, factories, factory_healthcheck, vehicle_healthcheck, sector_healthcheck"