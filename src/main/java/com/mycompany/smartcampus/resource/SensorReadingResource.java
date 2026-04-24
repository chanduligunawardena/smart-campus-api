package com.mycompany.smartcampus.resource;

import com.mycompany.smartcampus.dto.ApiResponse;
import com.mycompany.smartcampus.exception.SensorUnavailableException;
import com.mycompany.smartcampus.model.Sensor;
import com.mycompany.smartcampus.model.SensorReading;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;

    public static final Map<String, List<SensorReading>> readingsBySensor = new HashMap<>();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getReadings() {
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse("Sensor not found."))
                    .build();
        }

        List<SensorReading> readings = readingsBySensor.get(sensorId);

        if (readings == null) {
            readings = new ArrayList<>();
        }

        return Response.ok(readings).build();
    }

    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ApiResponse("Sensor not found."))
                    .build();
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor is under maintenance and cannot accept new readings."
            );
        }

        if (reading == null || reading.getId() == null || reading.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse("Reading ID is required."))
                    .build();
        }

        List<SensorReading> readings = readingsBySensor.get(sensorId);

        if (readings == null) {
            readings = new ArrayList<>();
            readingsBySensor.put(sensorId, readings);
        }

        readings.add(reading);
        sensor.setCurrentValue(reading.getValue());

        return Response.created(
                URI.create("/api/v1/sensors/" + sensorId + "/readings/" + reading.getId())
        ).entity(reading).build();
    }
}