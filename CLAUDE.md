# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

`json-converter` — a Spring Boot 4.0.0 / Java 21 service (home-assignment codebase, see README.md)
that pulls employee data from several data sources returning JSON in different shapes, normalizes
every record into a common `Employee` model, and aggregates the results.

## Commands

```bash
./mvnw test                  # run the full test suite
./mvnw test -Dtest=ClassName # run a single test class
./mvnw spring-boot:run       # run the application
./mvnw compile                # compile only
```

No global Maven needed — always use the bundled wrapper (`mvnw` / `mvnw.cmd`).

## Architecture

Data flows through four layers, each with a `*ServiceDAO`/`*Service` interface plus one
implementation per JSON shape:

1. **`dao/DataSourceDAO`** — one implementation per external source
   (`DesignSourceDAO`, `EngineeringSourceDAO`, `LegacySystemSourceDAO`, `SecuritySourceDAO`,
   `GovernmentSourceDAO`). Each just holds an in-memory JSON string (`getData`/`setData`/`reset`)
   standing in for a real external call. All are `@Component`-registered and injected as
   `List<DataSourceDAO>`.
2. **`service/employee/map/JsonEmployeeMapService`** — one implementation per JSON *shape*
   (not per source): `ArrayJsonEmployeeMapService` (flat array, snake_case DTO fields via
   `ArrayEmployeeDTO`), `DictionaryJsonEmployeeMapService` (`users` keyed object),
   `NestedJsonEmployeeMapService` (`data.employees` nested array), and
   `ResultsJsonEmployeeMapService` (`results` array). Each implementation declares
   `boolean supports(JsonNode root)` (a structural predicate identifying its own shape) and parses
   its shape into `List<Employee>`, catching and logging exceptions internally (returns empty list,
   not a thrown exception).
3. **`service/employee/map/JsonEmployeeMapRouterService`** (implements `MapRouterService<Employee>`)
   — constructor-injects `List<JsonEmployeeMapService>` (Spring auto-collects every bean
   implementing the interface), parses the JSON tree once, and picks the first mapper whose
   `supports(root)` returns true. Adding a new JSON shape means adding a new
   `JsonEmployeeMapService` implementation only — the router itself never needs to change.
4. **`service/employee/load/EmployeeDataLoadService`** — `ConcurrentEmployeeDataLoadService` is the
   only implementation; it fans out over every `DataSourceDAO`, routes each source's raw JSON through
   `MapRouterService`, and aggregates into one `List<Employee>`.

`dto/Employee` is the common normalized record (`id`, `fullName`, `email`, `role`, `active`), built
via Lombok's `@Builder`. Per-source raw shapes live in `dto/*DTO` (currently just `ArrayEmployeeDTO`
for the array source — the dictionary/nested mappers read `JsonNode` directly instead of DTOs).

`ObjectMapper` is provided as a single Spring bean in `configuration/AppConfig`. Note the project
uses **Jackson 3** (`tools.jackson.*` — new package namespace, not `com.fasterxml.jackson.databind`)
for `ObjectMapper`/`JsonNode`, but `ArrayEmployeeDTO`'s `@JsonProperty` annotation is still imported
from `com.fasterxml.jackson.annotation` (the annotations-only jar, compatible with both Jackson
2 and 3 databind).

### Adding a new data source (same shape as an existing mapper)
Add a `DataSourceDAO` implementation only — routing and mapping are shape-based, not source-based.

### Adding a new JSON shape
Add a `JsonEmployeeMapService` implementation with its own `supports(JsonNode)` predicate, plus a
`DataSourceDAO` for the new source. No router edit needed — it's picked up automatically.

## Testing

JUnit 5 + Mockito (`MockitoExtension`) + AssertJ. Tests follow a `sut` (system under test) naming
convention and live under `src/test/java` mirroring the main package structure. Existing coverage:
one test class per mapper (`*JsonEmployeeMapServiceTest`), the router (`JsonEmployeeMapRouterServiceTest`),
and the load service (`ConcurrentEmployeeDataLoadServiceTest`, which includes a 100-source concurrency
stress test).
