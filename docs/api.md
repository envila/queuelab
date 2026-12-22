
# QueueLab — REST API Contract

## 1. Overview

The QueueLab REST API provides access to simulation
execution, persistence, retrieval, and export operations.

The API will be implemented using Spring Boot
during milestone v0.4.0.

Status: Planned.

## 2. API Conventions

- Base path: /api/v1
- Protocol: HTTP
- Data format: JSON
- Character encoding: UTF-8
- Resource identifiers: UUID
- Date and time format: ISO 8601
- Error format: RFC 9457 Problem Details

## 3. Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | /api/v1/simulations/run | Execute without saving | 200 |
| POST | /api/v1/simulations | Execute and save | 201 |
| GET | /api/v1/simulations | List saved simulations | 200 |
| GET | /api/v1/simulations/{id} | Retrieve a simulation | 200 |
| DELETE | /api/v1/simulations/{id} | Delete a simulation | 204 |
| GET | /api/v1/simulations/{id}/export | Export results as CSV | 200 |

## 4. Simulation Configuration

| Field | Type | Minimum | Maximum |
|---|---|---:|---:|
| employeeCount | Integer | 1 | 20 |
| arrivalRate | Integer | 1 | 300 |
| serviceTimeMinutes | Number | 0.5 | 30 |
| durationMinutes | Integer | 15 | 480 |

All configuration fields are required.

Time values received through the API are converted
to integer milliseconds using rounding to the nearest
millisecond before entering the simulation core.

## 5. Execute Simulation

POST /api/v1/simulations/run

Request body:

```json
{
  "employeeCount": 2,
  "arrivalRate": 30,
  "serviceTimeMinutes": 2,
  "durationMinutes": 60
}
```

Expected response: HTTP 200 OK.

```json
{
  "configuration": {
    "employeeCount": 2,
    "arrivalRate": 30,
    "serviceTimeMinutes": 2,
    "durationMinutes": 60
  },
  "metrics": {
    "totalCustomers": 30,
    "customersServed": 30,
    "averageWaitingTimeMinutes": 0.0,
    "maximumWaitingTimeMinutes": 0.0,
    "employeeUtilization": 50.0,
    "maximumQueueLength": 0,
    "pendingCustomers": 0,
    "throughput": 30.0
  }
}
```

This example corresponds to reference scenario QL-002.

The response values are manually calculated expectations,
not results from an implemented API.

Executing an unsaved simulation must not create
database records.

## 6. Save Simulation

POST /api/v1/simulations

Request body:

```json
{
  "name": "Standard staffing scenario",
  "configuration": {
    "employeeCount": 2,
    "arrivalRate": 30,
    "serviceTimeMinutes": 2,
    "durationMinutes": 60
  }
}
```

The server executes the simulation and persists its
configuration and calculated results.

The simulation name must contain between 1 and 100
characters after trimming whitespace.

Expected response: HTTP 201 Created.

The response includes:

- Simulation identifier.
- Simulation name.
- Creation timestamp.
- Engine version.
- Simulation configuration.
- Calculated metrics.

The Location header identifies the newly created resource.

Configuration and results must be persisted within
a single database transaction.

## 7. List Saved Simulations

GET /api/v1/simulations?page=0&size=20

Default behavior:

- Zero-based page numbering.
- Default page size of 20.
- Most recently created simulations first.

The response contains simulation summaries and
pagination metadata.

## 8. Retrieve Simulation

GET /api/v1/simulations/{id}

Returns the saved simulation configuration,
metadata, and performance metrics.

Expected responses:

- 200 OK when the simulation exists.
- 404 Not Found when the simulation does not exist.

## 9. Delete Simulation

DELETE /api/v1/simulations/{id}

Deletes the saved simulation and its associated results.

Expected responses:

- 204 No Content when deletion succeeds.
- 404 Not Found when the simulation does not exist.

A successful deletion returns no response body.

## 10. Export Simulation

GET /api/v1/simulations/{id}/export

Response content type:

    text/csv; charset=UTF-8

Example CSV:

```csv
metric,value,unit
totalCustomers,30,customers
customersServed,30,customers
averageWaitingTime,0.0,minutes
maximumWaitingTime,0.0,minutes
employeeUtilization,50.0,percent
maximumQueueLength,0,customers
pendingCustomers,0,customers
throughput,30.0,customers/hour
```

CSV files use consistent decimal formatting.

Unsaved simulation results may be exported directly
by the frontend without database persistence.

## 11. Metric Units

| Metric | Unit |
|---|---|
| totalCustomers | Customers |
| customersServed | Customers |
| averageWaitingTimeMinutes | Minutes |
| maximumWaitingTimeMinutes | Minutes |
| employeeUtilization | Percentage from 0 to 100 |
| maximumQueueLength | Customers |
| pendingCustomers | Customers |
| throughput | Customers per hour |

Waiting time metrics may be null when no customer
has started service.

## 12. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request without response body |
| 400 | Invalid request |
| 404 | Resource not found |
| 405 | HTTP method not supported |
| 415 | Unsupported media type |
| 500 | Unexpected server error |

## 13. Error Handling

Errors will follow RFC 9457 Problem Details.

Example validation error:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "employeeCount must be between 1 and 20.",
  "instance": "/api/v1/simulations/run"
}
```

Error responses must not expose internal stack traces,
database credentials, or implementation details.

Centralized exception handling will be implemented
using RestControllerAdvice.

## 14. DTO Strategy

API request and response DTOs remain separate
from simulation domain objects and persistence entities.

The API is responsible for:

- Request validation.
- Conversion between external and internal units.
- Mapping domain results into response DTOs.
- Consistent serialization and error handling.

## 15. Frontend Responsibilities

The frontend is responsible for:

- Simulation configuration forms.
- Interactive event playback.
- Playback speed, pause, and reset controls.
- Scenario comparison.
- Visualization of performance metrics.
- CSV export of unsaved simulations.

Separate API endpoints are not required for playback
controls or scenario comparison.

## 16. Security Considerations

Authentication is outside the initial product scope.

Public deployment must restrict unauthorized
persistence and deletion operations.

UUID identifiers are not an authorization mechanism.

No real customer or employee personal data is required.

## 17. Future Extensions

Future versions may introduce:

- Configurable queue strategies.
- Variable arrival and service parameters.
- Random seeds for reproducibility.
- Simulation event history.
- Time-series performance metrics.

The exact event history response structure will be
defined before frontend playback implementation.
