# Smart Campus – Sensor & Room Management API

**Module:** 5COSC022W Client-Server Architectures

This project implements a RESTful API for the University of Westminster's "Smart Campus" initiative using **JAX-RS (Jersey 2.32)** deployed on **Apache Tomcat 9**. The API manages campus Rooms and the Sensors deployed within them, following REST architectural principles including a logical resource hierarchy, meaningful HTTP status codes, and structured JSON responses.


```
/api/v1                              ← Discovery endpoint
/api/v1/rooms                        ← Room collection
/api/v1/rooms/{roomId}               ← Individual room
/api/v1/sensors                      ← Sensor collection (filterable by ?type=)
/api/v1/sensors/{sensorId}           ← Individual sensor
/api/v1/sensors/{sensorId}/readings  ← Reading history (sub-resource)
```

### Technology Stack

- **Language:** Java 8
- **Framework:** JAX-RS 2.x via Jersey 2.32
- **Server:** Apache Tomcat 9
- **Build Tool:** Maven
- **Data Storage:** `ConcurrentHashMap` (in-memory, thread-safe)
- **JSON:** Jackson (via `jersey-media-json-jackson`)

### Project Package Structure

```
com.smartcampus/
├── MyApplication.java              ← @ApplicationPath("/api/v1"), registers all classes
├── model/
│   ├── Room.java
│   ├── Sensor.java
│   └── SensorReading.java
├── resource/
│   ├── DiscoveryResource.java      ← GET /api/v1
│   ├── RoomResource.java           ← /api/v1/rooms
│   ├── SensorResource.java         ← /api/v1/sensors
│   └── SensorReadingResource.java  ← sub-resource for readings
├── exception/
│   ├── RoomNotEmptyException.java
│   ├── LinkedResourceNotFoundException.java
│   └── SensorUnavailableException.java
├── mapper/
│   ├── RoomNotEmptyExceptionMapper.java        ← 409 Conflict
│   ├── LinkedResourceNotFoundExceptionMapper.java ← 422 Unprocessable Entity
│   ├── SensorUnavailableExceptionMapper.java   ← 403 Forbidden
│   └── GlobalExceptionMapper.java              ← 500 Internal Server Error
└── filter/
    └── LoggingFilter.java                      ← Request & Response logging
```

---

## Build & Run Instructions

### Prerequisites

- **Java JDK 8+** installed (`java -version`)
- **Apache Maven 3.6+** installed (`mvn -version`)
- **Apache Tomcat 9** downloaded and extracted

### Step 1 – Clone the repository

```bash
git clone https://github.com/[your-username]/SmartCampusAPI.git
cd SmartCampusAPI
```

### Step 2 – Build the WAR file

```bash
mvn clean package
```

A successful build produces:  
`target/SmartCampusAPI-1.0-SNAPSHOT.war`

### Step 3 – Deploy to Tomcat

Copy the WAR into Tomcat's `webapps` directory:

```bash
cp target/SmartCampusAPI-1.0-SNAPSHOT.war /path/to/apache-tomcat-9/webapps/SmartCampusAPI.war
```

### Step 4 – Start Tomcat

```bash
# On Linux/macOS
/path/to/apache-tomcat-9/bin/startup.sh

# On Windows
/path/to/apache-tomcat-9/bin/startup.bat
```

### Step 5 – Verify the server is running

Open your browser or run:
```bash
curl http://localhost:8080/SmartCampusAPI/api/v1
```

You should receive a JSON discovery response.

### Stopping Tomcat

```bash
/path/to/apache-tomcat-9/bin/shutdown.sh
```

---

## Sample curl Commands

### 1. Discovery Endpoint – GET /api/v1
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1 \
     -H "Accept: application/json"
```
**Expected Response (200 OK):**
```json
{
  "name": "Smart Campus Sensor & Room Management API",
  "version": "v1",
  "contact": "admin@smartcampus.university.ac.uk",
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

---

### 2. Get All Rooms – GET /api/v1/rooms
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms \
     -H "Accept: application/json"
```
**Expected Response (200 OK):** JSON array of all seeded rooms.

---

### 3. Create a New Room – POST /api/v1/rooms
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
     -H "Content-Type: application/json" \
     -d '{"id":"LAB-202","name":"Physics Lab","capacity":25}'
```
**Expected Response (201 Created):** The created room object.

---

### 4. Register a New Sensor (with room validation) – POST /api/v1/sensors
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
     -H "Content-Type: application/json" \
     -d '{"id":"TEMP-002","type":"Temperature","status":"ACTIVE","currentValue":22.0,"roomId":"LAB-202"}'
```
**Expected Response (201 Created):** The created sensor object.

---

### 5. Filter Sensors by Type – GET /api/v1/sensors?type=CO2
```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=CO2" \
     -H "Accept: application/json"
```
**Expected Response (200 OK):** JSON array containing only CO2 sensors.

---

### 6. Add a Sensor Reading – POST /api/v1/sensors/{sensorId}/readings
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
     -H "Content-Type: application/json" \
     -d '{"value":23.5}'
```
**Expected Response (201 Created):** The created reading with auto-generated ID and timestamp.

---

### 7. Get Reading History – GET /api/v1/sensors/{sensorId}/readings
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
     -H "Accept: application/json"
```
**Expected Response (200 OK):** JSON array of all readings for the sensor.

---

### 8. Attempt to delete a room that has sensors – demonstrates 409 Conflict
```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301
```
**Expected Response (409 Conflict):**
```json
{
  "status": "409 Conflict",
  "error": "Room Not Empty",
  "message": "Room LIB-301 cannot be deleted because it still has 1 sensor(s) assigned to it."
}
```

---

### 9. Post a reading to a MAINTENANCE sensor – demonstrates 403 Forbidden
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/OCC-001/readings \
     -H "Content-Type: application/json" \
     -d '{"value":10.0}'
```
**Expected Response (403 Forbidden):**
```json
{
  "status": "403 Forbidden",
  "error": "Sensor Unavailable",
  "message": "Sensor OCC-001 is currently under MAINTENANCE and cannot accept new readings."
}
```

---

### 10. Create sensor with non-existent room – demonstrates 422 Unprocessable Entity
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
     -H "Content-Type: application/json" \
     -d '{"id":"CO2-999","type":"CO2","status":"ACTIVE","currentValue":0,"roomId":"FAKE-999"}'
```
**Expected Response (422 Unprocessable Entity):**
```json
{
  "status": "422 Unprocessable Entity",
  "error": "Linked Resource Not Found",
  "message": "Room with ID 'FAKE-999' does not exist. Cannot register sensor."
}
```

---

## Report – Answers to Questions

### Part 1 – Setup & Discovery

**Q: Explain the default lifecycle of a JAX-RS Resource class. Is a new instance created per request or is it a singleton? How does this affect in-memory data management?**

By default, JAX-RS creates a **new instance of every resource class for each incoming HTTP request** (per-request scope). This means instance variables on the resource class would be reset on every request and cannot reliably hold state between calls.

This has a critical implication for in-memory data management: if each request creates a fresh object, any data stored as instance fields would be lost immediately after the response is sent. To prevent this data loss, this project follows the tutorial pattern of declaring all data stores as `static final ConcurrentHashMap` fields. Because `static` fields belong to the **class** (loaded once by the JVM classloader), not to any individual instance, the data persists for the entire lifetime of the application regardless of how many resource instances are created.

The choice of `ConcurrentHashMap` is equally important. Since JAX-RS creates objects per-request and multiple requests can execute concurrently on different threads, using a plain `HashMap` or `ArrayList` would introduce race conditions where two threads could simultaneously modify the collection and corrupt it. `ConcurrentHashMap` provides thread-safe operations without requiring explicit `synchronized` blocks, making it the correct choice for this architecture.

---

**Q: Why is Hypermedia (HATEOAS) considered a hallmark of advanced RESTful design? How does it benefit client developers over static documentation?**

HATEOAS (Hypermedia As The Engine Of Application State) means that an API response includes navigational **links** to related resources and available actions, rather than just raw data. This mirrors how a web browser works: a user does not memorise every URL on a website; instead they follow links presented on each page.

For client developers, this provides several advantages over static documentation. First, **discoverability** is built into the API itself – a client can start at the root endpoint and navigate to any resource without consulting external docs. Second, **loose coupling** is achieved: if a server changes a URL structure, it updates the links in responses and clients that follow those links continue to work without code changes. Third, it enables the API to **guide clients through valid workflows** by only including links to permitted actions in a given state, reducing invalid requests. This project implements a basic form of this in the discovery endpoint at `GET /api/v1`, which returns a map of primary resource paths.

---

### Part 2 – Room Management

**Q: What are the implications of returning only IDs versus full room objects in a list response?**

Returning **only IDs** produces extremely small payloads, minimising network bandwidth. However, it forces the client to issue one additional HTTP request per room (a pattern called N+1 requests) to fetch each room's full details. This dramatically increases latency, especially for large collections, and places unnecessary load on both the server and network.

Returning **full room objects** in a single response increases the initial payload size but eliminates those follow-up requests. The client can render a complete list from a single round trip. This is the preferred approach for typical use cases and is what this implementation uses, returning `List<Room>` directly. If payloads become very large, pagination can be introduced to limit response size per request.

---

**Q: Is the DELETE operation idempotent in your implementation? Justify your answer.**

Idempotency means that making the same request multiple times produces the same server-side state as making it once.

In this implementation, `DELETE /api/v1/rooms/{roomId}` is **idempotent in terms of final state** but **not in terms of the HTTP response code**. The first DELETE on an existing, empty room removes it from the store and returns `204 No Content`. A second identical DELETE finds no room in the store and returns `404 Not Found`. The underlying data state is the same after both calls (the room is absent), satisfying the idempotency requirement from a REST principles perspective. HTTP's specification for DELETE states idempotency applies to the resource state, not necessarily the status code, so this behaviour is standard and correct.

---

### Part 3 – Sensor Operations & Linking

**Q: What are the technical consequences if a client sends data in a different format (e.g., text/plain) to a method annotated with @Consumes(MediaType.APPLICATION_JSON)?**

When a client sends a request with a `Content-Type: text/plain` header to an endpoint annotated with `@Consumes(MediaType.APPLICATION_JSON)`, JAX-RS performs **content negotiation**. The runtime finds no resource method that can consume `text/plain`, so it immediately returns **`415 Unsupported Media Type`** without ever invoking the method. The request body is never read or deserialized.

This is entirely handled by the JAX-RS framework: the `@Consumes` annotation acts as a gatekeeper, allowing the runtime to reject incompatible requests early and protecting the method from attempting to parse data it cannot understand. This same mechanism applies if a client sends `application/xml` when `application/json` is declared.

---

**Q: Contrast @QueryParam filtering (e.g., ?type=CO2) with path-based filtering (e.g., /sensors/type/CO2). Why is the query parameter approach superior for filtering?**

The **path segment** approach (`/sensors/type/CO2`) is semantically incorrect because it implies that `type/CO2` is a distinct resource with its own identity. REST path segments are designed to identify **resources** (nouns), not to perform search or filtering operations. This design also becomes unmanageable as filters multiply: `/sensors/type/CO2/status/ACTIVE/building/A` is clunky and hard to parse.

The **query parameter** approach (`/sensors?type=CO2`) treats the base URL `/sensors` as the resource (the entire sensor collection) and uses query parameters as optional criteria that **refine the representation** returned from that resource. This aligns perfectly with how HTTP is designed. It allows combining multiple filters naturally (`?type=CO2&status=ACTIVE`), it allows the base URL without parameters to return the full collection, and it correctly signals to caches, proxies, and developers that this is a filtered view rather than a distinct resource. This is why `@QueryParam` is the standard JAX-RS approach for search and filtering.

---

### Part 4 – Deep Nesting with Sub-Resources

**Q: Discuss the architectural benefits of the Sub-Resource Locator pattern.**

The Sub-Resource Locator pattern (a method with `@Path` but no HTTP method annotation that returns another resource object) provides several significant architectural advantages over placing all nested paths in a single massive controller class.

First, it enforces the **Single Responsibility Principle**: `SensorResource` manages the sensor collection, while `SensorReadingResource` exclusively manages the reading history for one sensor. Each class is focused, smaller, and easier to test independently.

Second, it improves **maintainability and scalability**. Adding new operations on readings (e.g., averaging, deleting a reading) only touches `SensorReadingResource`, leaving `SensorResource` unchanged. In a large API with dozens of resources, having a single God-class for all paths would become unmanageable.

Third, the locator method receives the `sensorId` at delegation time and passes it as a constructor argument to the sub-resource. This cleanly **encapsulates context**: `SensorReadingResource` always knows which sensor it is serving without needing to re-parse path parameters in every method. The JAX-RS runtime handles the URL matching and delegates seamlessly.

---

### Part 5 – Error Handling, Exception Mapping & Logging

**Q: Why is HTTP 422 often considered more semantically accurate than 404 when the issue is a missing reference inside a valid JSON payload?**

`404 Not Found` means the **requested URL path** does not correspond to any known resource on the server. Using 404 when a `roomId` inside a POST body is invalid would be misleading: the URL `POST /api/v1/sensors` exists and was found successfully.

`422 Unprocessable Entity` means the server understood the request's content type, successfully parsed the JSON body, but found that the **business logic or semantic content** of the payload is invalid. In this case, the JSON is syntactically correct, the endpoint exists, but the `roomId` field references a room that does not exist in the system. The request cannot be fulfilled not because of a missing URL, but because of a **broken reference inside the payload**. HTTP 422 conveys this distinction precisely, making the API more communicative and allowing client developers to understand immediately that the problem lies in the data they sent, not in the URL they called.

---

**Q: From a cybersecurity standpoint, explain the risks of exposing Java stack traces to external API consumers.**

Exposing raw Java stack traces to external clients is a serious security vulnerability known as **information disclosure**. An attacker can gather several types of sensitive intelligence from a stack trace:

**Technology fingerprinting** – The trace reveals the exact framework, library versions, and Java version in use (e.g., `org.glassfish.jersey 2.32`). The attacker can then search public vulnerability databases (CVE lists) for known exploits targeting that exact version.

**Internal architecture mapping** – Full qualified class names and package structures (e.g., `com.smartcampus.resource.SensorResource`) reveal the internal design of the application, helping an attacker understand the codebase without access to the source.

**File path disclosure** – Some traces include absolute file paths on the server, which reveals the operating system, username, and directory structure.

**Business logic clues** – Exception messages such as `NullPointerException at line 47` or `ConcurrentModificationException` can indicate edge cases and weaknesses in business logic that an attacker can deliberately trigger and exploit.

This project addresses all of these risks through the `GlobalExceptionMapper`, which catches every unhandled `Throwable`, logs the full detail internally using `java.util.logging.Logger` (only visible in server logs), and returns a generic, safe `500 Internal Server Error` JSON response to the client with no internal detail whatsoever.

---

**Q: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than adding Logger.info() calls inside every resource method?**

Adding logging statements inside every individual resource method violates the **Don't Repeat Yourself (DRY)** principle. If the logging format needs to change, every single method across all resource classes must be edited individually, which is error-prone and time-consuming.

JAX-RS filters implement the **Cross-Cutting Concerns** pattern. By implementing `ContainerRequestFilter` and `ContainerResponseFilter` in a single `@Provider`-annotated class, the logging logic is defined **once** and applied automatically to **every request and response** that passes through the JAX-RS runtime. This guarantees consistent, complete coverage: no resource method can be accidentally missed, and new resource classes added in the future are automatically logged without any additional code.

It also keeps resource classes clean and focused purely on business logic, separating concerns properly. Other cross-cutting concerns handled the same way include authentication, CORS headers, and request validation.
