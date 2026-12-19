# SportHub - Facilities Service
The Facilities Service manages sport facilities, their spaces and opening hours.

For example, a facility is a sports centre and spaces are areas within the facilities that users can book, such as tennis courts or a basketball hall.

## Project structure

The root `pom.xml` aggregates three Maven modules with dependencies `api -> service -> persistence`:

* `api` — REST endpoints, application configuration and the runnable Quarkus application.
* `service` — business logic.
* `persistence` — entities and data access.

All modules inherit the `si.sporthub` group ID and shared settings from the root POM.
Java sources belong in each module's `src/main/java/si/sporthub/<module>` directory.
Application configuration is in `facilities-api`.

Build all modules from the project root:

```powershell
.\mvnw.cmd verify
```

Run the packaged application:

```powershell
java -jar api/target/quarkus-app/quarkus-run.jar
```

## Features
* Browse facilities and list the spaces at each one
* Add, update and remove facilities and spaces
* Set opening hours and booking slot lengths for each space

## REST api
| Method | Path | Purpose |
|:---|:---|:---|
| POST| /facilities| Create a facility|   
| GET| /facilities| Retrieve all facilities|
| GET| /facilities/{facilityId}| Retrieve a facilitie|
| PATCH| /facilities/{facilityId}| Update a facilitie|   
| DELETE| /facilities/{facilityId}| Delete a facility|   
| POST| /facilities/{facilityId}/spaces| Create a spaces within a facility|   
| GET| /facilities/{facilityId}/spaces| Retrieve spaces within a facility|
| GET| /spaces| Retrieve all space|   
| GET| /spaces/{spaceid}| Retrieve a space|   
| PATCH| /spaces/{spaceid}| Update a space|   
| DELETE| /spaces/{spaceid}| Delete a space|   

## Filtering

### GET /facilities

| Query parameter | Type | Purpose |
|---|---|---|
| name | String | Search by facility name |
| city| String | Filter by city |
| sport| String | Filter by supported sport |
| limit| Integer | Maximum number of results |
| offset | Integer | Number of results to skip |

### GET /spaces

| Query parameter | Type | Purpose |
|---|---|---|
| name | String | Search by space name |
| city | String | Filter by city |
| sport| String | Filter by sport |
| indoor | Boolean | Filter indoor or outdoor spaces |
| minPrice | BigDecimal | Minimum hourly price |
| maxPrice| BigDecimal | Maximum hourly price |
| minCapacity | Integer | Minimum space capacity |
| slotDuration | Integer | Filter by slot duration in minutes |
| sortBy| String | Sort by price, name or capacity |
| order| String | ASC or DESC |
| limit| Integer | Maximum number of results |
| offset | Integer | Number of results to skip |
