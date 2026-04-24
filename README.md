# Smart Campus REST API (JAX-RS)

##  Overview

This project implements a RESTful API for managing Rooms, Sensors, and Sensor Readings in a Smart Campus environment using JAX-RS (Jersey).

The API supports:
- Room creation and management
- Sensor registration and linking to rooms
- Filtering sensors by type
- Recording and retrieving sensor readings
- Advanced error handling using Exception Mappers

The system uses in-memory data structures (HashMap, ArrayList) as required.

##  How to Run the Project

1. Open the project in NetBeans  
2. Right-click the project → Clean and Build
3. Run the project using Apache Tomcat  
4. Access the API at:

http://localhost:8080/SmartCampusAPI/api/v1


## 🔍 API Endpoints

| Resource  | Endpoint                       |
|-----------|--------------------------------|
| Discovery | GET /api/v1                    |
| Rooms     | /api/v1/rooms                  |
| Sensors   | /api/v1/sensors                |
| Readings  | /api/v1/sensors/{id}/readings  |


## Sample curl Commands

### 1. Get API Info
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1

### 2. Create Room
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"ENG-101","name":"Engineering Lab","capacity":50}'

### 3. Get All Rooms
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms

### 4. Create Sensor
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":0,"roomId":"ENG-101"}'

### 5. Filter Sensors
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"

### 6. Add Reading
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"id":"R1","timestamp":1710000000,"value":26.5}'


# Conceptual Report Answers

## Part 1: Service Architecture & Setup

### Q1. Default lifecycle of a JAX-RS Resource class

By default, JAX-RS resource classes use a **per-request lifecycle**. This means a new instance of the resource class is created for each incoming HTTP request, unless the developer explicitly configures it as a singleton.

This design helps reduce problems with instance variables because each request gets its own resource object. However, in this coursework, the API stores rooms, sensors, and readings using shared in-memory data structures such as 'HashMap' and 'ArrayList'. Since these structures are static/shared, multiple requests can access them at the same time.

This can cause issues such as:
- race conditions
- inconsistent data
- lost updates when multiple clients modify data at the same time

To reduce these risks, shared data structures should be handled carefully. In a production system, thread-safe collections such as 'ConcurrentHashMap', or synchronization mechanisms, would be used to protect shared data. Since this coursework uses in-memory collections as required, the implementation keeps the logic simple but still considers the risk of concurrent access.


### Q2. Why Hypermedia / HATEOAS is important

Hypermedia, also known as HATEOAS, is considered an advanced RESTful design principle because it allows API responses to include links to related resources and possible next actions.

Instead of forcing client developers to hardcode every endpoint, the API can guide them by returning navigational links inside the response. For example, a discovery endpoint can return links to '/rooms', '/sensors', and other resource collections.

This benefits client developers because:
- they can discover available endpoints from the API response
- they rely less on static documentation
- the client becomes more flexible if API paths change
- navigation becomes easier and more self-descriptive

Compared to static documentation, HATEOAS makes the API more discoverable and reduces tight coupling between the client and server.


## Part 2: Room Management

### Q1. Returning only IDs vs returning full room objects

Returning only room IDs reduces the size of the response. This saves network bandwidth and can improve performance, especially when there are many rooms. However, it also means the client must send additional requests to retrieve full details for each room.

Returning full room objects uses more bandwidth because the response contains more data. However, it reduces client-side processing because the client receives all room details in one request, such as the room ID, name, capacity, and assigned sensor IDs.

Therefore:
- returning only IDs is more bandwidth-efficient
- returning full objects is more convenient for the client
- full objects reduce the need for multiple API calls

In this implementation, returning full room objects is suitable because it gives clients complete room information immediately and keeps the API easier to use.


### Q2. Is the DELETE operation idempotent?

Yes, the DELETE operation is idempotent in this implementation.

An operation is idempotent if performing it multiple times results in the same final system state. When a client sends a DELETE request for a room, the first successful request removes the room from the in-memory collection.

If the same DELETE request is sent again, the room no longer exists, so the API returns a '404 Not Found' response. Even though the response is different from the first request, the final state of the system remains the same: the room is still deleted.

If the room has sensors assigned, the DELETE request is blocked and a '409 Conflict' response is returned. Sending the same blocked request repeatedly also keeps the system state unchanged because the room is not deleted.

Therefore, the DELETE operation is idempotent because repeated identical requests do not create additional side effects after the first outcome.


## Part 3: Sensor Operations & Linking

### Q1. Effect of '@Consumes(MediaType.APPLICATION_JSON)'

The '@Consumes(MediaType.APPLICATION_JSON)' annotation tells JAX-RS that the POST method only accepts request bodies in JSON format.

This means the client should send the request with:
'Content-Type: application/json'

If a client sends data in another format, such as 'text/plain' or 'application/xml', JAX-RS will not process the request as valid input for that method. JAX-RS uses message body readers to convert incoming request data into Java objects. These readers are selected based on the request’s 'Content-Type'.

If the content type does not match 'application/json', JAX-RS cannot find a suitable reader for the expected format and rejects the request before it reaches the resource method.

The usual result is:
'415 Unsupported Media Type'

This behaviour is useful because it protects the API from unexpected input formats and ensures that the resource method only processes valid JSON data.


### Q2. Why '@QueryParam' is better than path-based filtering

Using `@QueryParam` is generally better for filtering and searching collections because filters are optional conditions applied to an existing resource collection.

For example:

'GET /api/v1/sensors?type=CO2'

means the client is requesting the sensors collection, but only wants sensors where the type is CO2.

An alternative path such as:

'/api/v1/sensors/type/CO2'

makes the URL look like 'type/CO2' is a separate resource hierarchy. This is less flexible and can become difficult to extend when more filters are needed.

Query parameters are better because they:
- clearly represent optional filtering criteria
- allow multiple filters, such as '?type=CO2&status=ACTIVE'
- keep the base resource path clean
- are easier to extend for searching, sorting, and pagination
- follow common RESTful API design practice for filtering collections

Therefore, '@QueryParam' is more suitable for flexible searching and filtering than placing filter values directly in the URL path.


## Part 4: Deep Nesting with Sub-Resources

### Q1. Benefits of the Sub-Resource Locator pattern

The Sub-Resource Locator pattern improves API structure by delegating nested resource logic to separate classes.

In this coursework, sensor readings belong to a specific sensor, so the nested path is:

'/api/v1/sensors/{sensorId}/readings'

Instead of placing all sensor and reading logic inside one large 'SensorResource' class, the readings logic is delegated to a separate 'SensorReadingResource' class.

This has several benefits:
- improves separation of concerns
- keeps each resource class focused on one responsibility
- makes the code easier to read and maintain
- avoids creating one large controller with too many endpoints
- makes the API easier to extend in the future

For large APIs, this pattern helps manage complexity because each nested resource can be developed, tested, and maintained independently.


## Part 5: Advanced Error Handling & Exception Mapping

### Q1. Why HTTP 422 is more accurate than 404 for a missing reference inside JSON

HTTP '422 Unprocessable Entity' is more semantically accurate than '404 Not Found' when the request body contains a missing or invalid reference.

In this case, the client sends a POST request to create a sensor. The endpoint exists, and the JSON format is valid. However, the 'roomId' inside the JSON refers to a room that does not exist.

A '404 Not Found' would suggest that the requested URL or endpoint could not be found. That is not the problem here. The problem is that the request content is logically invalid.

Therefore, '422 Unprocessable Entity' is more accurate because:
- the endpoint exists
- the JSON syntax is valid
- the server understands the request
- but the request cannot be processed because the referenced room does not exist

This makes the error response clearer and more meaningful for API clients.


### Q2. Cybersecurity risks of exposing Java stack traces

Exposing internal Java stack traces to external API consumers is a cybersecurity risk because it reveals sensitive implementation details about the server.

A stack trace can expose:
- package names
- class names
- method names
- file paths
- framework or library details
- server-side logic flow
- possible weak points in the application

An attacker could use this information to understand how the system is structured and identify possible vulnerabilities. For example, knowing framework versions or internal class names can help attackers search for known exploits or craft targeted attacks.

To prevent this, the API should not return raw stack traces or default server error pages. Instead, a global `ExceptionMapper<Throwable>` should return a generic `500 Internal Server Error` response with a safe JSON message. This keeps internal error details hidden while still informing the client that an unexpected error occurred.


### Q3. Why JAX-RS filters are better for logging

JAX-RS filters are useful for cross-cutting concerns such as logging because they allow logging logic to be handled in one central place instead of being repeated in every resource method.

If 'Logger.info()' statements are manually added inside every endpoint, the code becomes repetitive, harder to maintain, and more likely to become inconsistent. Some methods may log different details, and some may be missed completely.

Using 'ContainerRequestFilter' and 'ContainerResponseFilter' is better because:
- every incoming request can be logged automatically
- every outgoing response status can be logged automatically
- logging is consistent across the whole API
- resource methods remain clean and focused on business logic
- future changes to logging only need to be made in one class

This makes filters a better design choice for observability and maintainability.

##  Conclusion

This API demonstrates key RESTful principles including resource-based design, proper use of HTTP methods, and stateless communication.

It incorporates:
- Query parameter-based filtering for flexible searches
- Sub-resource locator pattern for modular design
- Exception mapping for structured and secure error handling
- Logging filters for improved observability

Overall, the system is robust, maintainable, and aligned with REST best practices while satisfying all coursework requirements.
