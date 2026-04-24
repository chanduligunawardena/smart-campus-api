package com.mycompany.smartcampus.exceptionmapper;

import com.mycompany.smartcampus.exception.LinkedResourceNotFoundException;
import java.util.HashMap;
import java.util.Map;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", "Invalid Reference");
        error.put("message", ex.getMessage());

        return Response.status(422)   // Unprocessable Entity
                .entity(error)
                .build();
    }
}