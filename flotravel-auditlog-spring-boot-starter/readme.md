Flotravel AuditLog Spring Boot Starter
📖 Overview
The AuditLog Starter provides a simple way to capture and persist audit events across your Spring Boot applications.
It integrates seamlessly with controllers and services using the @Auditable annotation, automatically logging request/response details, metadata, and correlation IDs for traceability.

Supports persistence to MongoDB and integration with ELK (Elasticsearch, Logstash, Kibana) for centralized log analysis.

🚀 Features
@Auditable annotation for controllers and methods.

Automatic capture of:

Action, resource, actor details.

Request/response bodies (configurable).

HTTP metadata (endpoint, method, status code, duration).

Correlation/trace IDs for distributed tracing.

Pluggable AuditEventService for persistence.

Ready for ELK dashboards and Kibana queries.

📦 Installation
Add the dependency to your Spring Boot project:

xml
<dependency>
  <groupId>com.flotravel</groupId>
  <artifactId>flotravel-auditlog-spring-boot-starter</artifactId>
  <version>1.0.0-SNAPSHOT</version>
</dependency>
Make sure you’ve built and installed the starter locally:

bash
cd flotravel-auditlog-spring-boot-starter
mvn clean install
⚙️ Configuration
In application.yml:

yaml
audit:
  enabled: true
  excludedPaths:
    - /actuator
    - /health
  logRequestBody: true
  logResponseBody: true
🛠 Usage
Annotate Controllers
java
@RestController
@RequestMapping("/api/booking")
@Auditable(resource = EntityTypes.Booking)
public class BookingController {

    @PostMapping
    @Auditable(action = ControllerActions.Create, logRequestBody = true, logResponseBody = true)
    public ResponseEntity<Booking> createReservation(@RequestBody CreateBookingRequest request) {
        // business logic
    }
}
Captured Fields
action → Business action (e.g. CREATE_RESERVATION)

resource → Entity type (e.g. Booking)

actorUserId, actorRoleId, actorDisplayName → From headers

traceId → Correlation ID for distributed tracing

metadata → Request/response bodies, endpoint, method, status, duration

📊 ELK Integration
Each audit event includes a traceId.

In Kibana, filter logs by:

Code
traceId: "8c42447e-49d5-49aa-a647-8d9cde19f9f1"
Build dashboards to visualize:

Request flows by traceId

Error counts per action

Latency distributions

🖥 Frontend (Planned)
A React page will provide:

Table view of audit logs

Filters by traceId, action, resource, date range

Drill‑down into request/response payloads

🤝 