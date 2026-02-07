package com.example.smarteurosupply.job;

import com.example.smarteurosupply.service.VehicleStatusService;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleHealthCheckScheduler {
    private final VehicleStatusService vehicleStatusService;
    private final InfluxDBClient influxDBClient;

    @Value("${spring.influx.org}")
    private String org;

    @Value("${spring.influx.vehicles-healthcheck-bucket}")
    private String vehiclesHealthcheckBucket;

    private final Long timeoutMinutes = 2L;

    @Scheduled(fixedRate = 60 * 1000)
    public void runPeriodicCheck() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeoutMinutes);

        List<Integer> inactiveIds = vehicleStatusService.markInactiveVehicles(cutoff);

        List<Point> points = new ArrayList<>();
        for (Integer id : inactiveIds) {
            points.add(Point.measurement("vehicle_status")
                    .addTag("vehicle_status_id", id.toString())
                    .addField("status", false)
                    .time(Instant.now(), WritePrecision.MS));
        }

        if (!points.isEmpty()) {
            WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();
            writeApi.writePoints(vehiclesHealthcheckBucket, org, points);
        }
    }
}
