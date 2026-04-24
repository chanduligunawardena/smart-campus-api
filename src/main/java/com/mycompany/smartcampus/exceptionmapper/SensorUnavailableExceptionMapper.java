package com.mycompany.smartcampus.exceptionmapper;

import com.mycompany.smartcampus.exception.SensorUnavailableException;
import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {

    @Override
    public Response toResponse(SensorUnavailableException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Sensor Unavailable");
        error.put("message", ex.getMessage());

        return Response.status(Response.Status.FORBIDDEN) // 403
                .entity(error)
                .build();
    }
}