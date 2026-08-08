# NOTES.md

## Introduction
For the analysis of this project, the first step was to read the repository's documentation and then review and try to understand the code, as well as grasp its intended objective. Once this was done, the next step was to review the tests, understand their purpose, execute them, and review the results. Following that, the corresponding fixes were implemented once the issues were identified, improving the code by trying to apply clean code principles, SOLID, and DRY as a premise.

## Issues found and how I addressed them

### 1. `ConcurrentEmployeeDataLoadService` was returning before its own async work finished

This was the actual reason 3 tests were red before I touched anything, so this was one the first points to analyze, 
and I implemented the next change:

```java
dataSources.forEach(source -> CompletableFuture.runAsync(() -> { ... result.addAll(employees); }));
return new ArrayList<>(result);
```

`CompletableFuture.runAsync` is fire-and-forget; nothing ever waits for those tasks, so
`getAllEmployees()` almost always returns before the sources have actually loaded. This only "worked" in
the original tests only by luck — small payloads finishing before the (single-threaded) assertion
ran. Fix: dispatch a `CompletableFuture<List<Employee>>` per source up front (still fully
parallel), then `map(CompletableFuture::join).flatMap(List::stream)` before returning. That also
let me drop the `CopyOnWriteArrayList` entirely — no more shared mutable state to reason about.
The empty `catch (Exception e) {}` around each source load is now `log.error(...)` via SLF4J
instead of silently disappearing to improve the logging in the application.

### 2. `JsonEmployeeMapRouterService` had a bug and not just a code style issue

```java
List result = new ArrayList<String>();   // instance field, on a @Service (singleton!)
...
public List map(String json) {
    if (...) { result = arrayJsonEmployeeMapService.parseFromJson(json); }
    else if (...) { result = dictionaryJsonEmployeeMapService.parseFromJson(json); }
    else if (...) { result = nestedJsonEmployeeMapService.parseFromJson(json); }
    return result;
}
```

`result` is a raw-typed **mutable field on a singleton bean**. If none of the branches match, the
method returns whatever was left over from a *previous, unrelated call* — that's a real data-leak
bug on concurrent traffic, not a nitpick. On top of that: `readTree(json)` was called three
separate times per invocation, there was no try/catch (inconsistent with every mapper it delegates
to, all of which swallow parse errors), and dependencies were field-injected instead of
constructor-injected (inconsistent with the rest of the codebase), also this is expense operation.

**Fix:** added `boolean supports(JsonNode root)` to `JsonEmployeeMapService`, so each mapper
declares its own shape predicate. The router now constructor-injects `List<JsonEmployeeMapService>`, 
parses the tree once, and does `mapServices.stream().filter(s -> s.supports(root)).findFirst()`. 
No instance state, proper try/catch, constructor injection. 
This will help for the second part of the task, to add a new data source without effort.

### 3. Use of `System.err.println` everywhere instead of real logging

All the mappers logged parse failures via
`System.err.println(exception.getMessage())` — no stack trace, no log level, invisible to any real
log aggregation. Swapped for SLF4J (`Logger`/`LoggerFactory`, already on the classpath transitively
via Spring Boot's default logging starter) at `error`/`warn` level depending on whether it's an
exception or an "unrecognized shape" case.

### 4. DAO `static` mutable field on a Spring singleton

All four `DataSourceDAO` implementations had `private static String DATA;` — `static` on a field
of a class that's *already* a singleton `@Component` is redundant at best and a real trap at worst
(if anything ever instantiates one directly instead of going through Spring — e.g. a future unit
test — every instance would silently share state through the static field). I checked: `setData()`
and `reset()` currently have zero callers anywhere in the app, so this wasn't live-broken today,
but it was wrong and cheap to fix. Changed to a plain instance field (`private String data =
DEFAULT;`) in all four DAOs, and applied the same pattern to the new `GovernmentSourceDAO`. Also
fixed a small inconsistency while I was in there: three of the four DAOs only initialized their
data in `reset()` (so `getData()` could return `null` before anyone called `reset()`); the fourth
initialized inline. Now all four initialize eagerly, consistently.

### 5. Test bug, duplicated across three test classes

```java
@ParameterizedTest
@ValueSource(strings = {"{", "{}", "["})
void parseFromJson_shouldReturnEmptyList_whenJsonIsIncorrect() {
    String json = "{";   // parameter never wired in — same input tested 3 times
    ...
}
```

`ArrayJsonEmployeeMapServiceTest`, `DictionaryJsonEmployeeMapServiceTest`, and
`NestedJsonEmployeeMapServiceTest` all had this — the `@ValueSource` values were declared but the
method took no parameter, so `{}` and `[` were never actually exercised for two of the three
mappers. This is exactly the kind of thing that gives false confidence in coverage. Fixed by adding
the missing `String json` parameter — no production code needed to change, all three mappers
already handled those inputs correctly.

### 6. Found while running the suite: two sibling tests contradicted each other

Not something I could've known before running the concurrency fix. In
`ConcurrentEmployeeDataLoadServiceTest`, one test (`shouldReturnAllEmployees`) explicitly keeps two
structurally-identical `Employee` records from different sources, while the sibling test
(originally named `shouldReturnUniqueEmployeesList`) asserted the *opposite* — that duplicates
collapse to one. No implementation satisfies both, and the aggregation logic (a plain union across
sources) never deduplicated in the first place — nothing in the spec asks it to. I fixed the test
assertion to match the actual, intended behavior and renamed it to
`shouldKeepStructurallyDuplicateEmployeesFromDifferentSources` so the name doesn't lie about what
it verifies. I did not touch the production aggregation logic — deduplication was never a
requirement, and "same `id`+`fullName`+... across two unrelated sources" isn't necessarily even the
same real employee, so silently merging them would be its own bug.

### 7. Additional: mixed Jackson package usage

`ArrayEmployeeDTO` imports `@JsonProperty` from `com.fasterxml.jackson.annotation` while the rest
of the codebase uses `tools.jackson.*` (Jackson 3's new package). I didn't just assume this was
fine — I ran the suite and confirmed `ArrayJsonEmployeeMapServiceTest` passes, which it wouldn't if
the annotations were being ignored. Jackson 3 kept the annotations-only module on the old package
for backward compatibility, so this is a correct (if slightly confusing-looking) import, not a bug.

## Part 2 — new source

Added `GovernmentSourceDAO` and `ResultsJsonEmployeeMapService` (`supports()` → `root.path("results").isArray()`). 
No DTO for this one — I followed the existing precedent: `ArrayJsonEmployeeMapService` is the only mapper using a
DTO, because its source is a genuinely flat, stable shape. `Dictionary` and `Nested` both read
`JsonNode` directly for their nested shapes, and the new "results" shape
(`personal.fullName`, `work.emailAddress`, `work.position`) is the same kind of nested case, so I
matched that convention rather than introducing a fourth style. `active` is
`"ACTIVE".equalsIgnoreCase(employmentStatus)` per the mapping table.

Note: **no edit to the router or to `ConcurrentEmployeeDataLoadServiceTest`** was
needed to wire this in — that's the payoff of fixing the router first.

I also updated the project's `CLAUDE.md` (architecture doc) since the router's old description —
"adding a new shape means adding a branch here" — was no longer true after this refactor and would
mislead the next person (or AI assistant) reading it.

## Key decisions and trade-offs

- **No abstract base class for the three (now four) mappers.** They extract fundamentally
  different element types — a typed DTO list, a `Map.Entry<String, JsonNode>` stream, and a
  `JsonNode` array stream. A shared generic base would need its own type parameter just to save
  ~5 lines of obviously-correct try/catch/log boilerplate. Not a good trade for a codebase this
  size. Worth reconsidering if a 5th/6th shape shows up and the duplication actually starts to hurt.
- **No abstract base class for the DAOs either**, for the same reason at an even smaller scale —
  the only shared logic is a 3-line get/set/reset triplet, and the bulk of each class is its
  hardcoded JSON literal, which a base class can't reduce anyway.
- **Kept the hardcoded JSON literals as string concatenation in the four original DAOs** rather
  than converting them to Java text blocks. It's a real readability win and genuinely free
  (`"""..."""` is available in Java 21), but touching four files of embedded sample data for pure
  formatting wasn't the highest-value use of the time box. The one new DAO I wrote
  (`GovernmentSourceDAO`) does use a text block, since there was no reason to write new code in the
  old style — that inconsistency is intentional and I'd clean up the other four in a follow-up pass
  rather than mix an unrelated formatting change into this diff.
- **Didn't build a richer partial-failure result type** for the load service (e.g. "3 of 5 sources
  loaded, here's what failed and why"). It's a legitimate question — should one dead source fail
  the whole aggregate, or degrade silently? — but nothing in the spec or existing tests asks for
  it, and guessing at an API shape nobody requested felt like the wrong kind of "gold-plating" for
  a time-boxed exercise.
- **Rewrote `JsonEmployeeMapRouterServiceTest` from a `@SpringBootTest` + `@MockitoBean` integration
  test to a plain `MockitoExtension` unit test.** It's consistent with every other test class in
  the suite and doesn't need a full Spring context to verify routing logic — faster and simpler.
  Added a case for "no mapper matches → empty list, no exception," which wasn't covered before.

## To analyze in the future

- **No REST controller exists in this codebase at all** (confirmed via grep — no
  `@RestController`/`@Controller` anywhere), even though `spring-boot-starter-webmvc` is a
  dependency. The README doesn't ask for an HTTP API, so I left this alone rather than guessing at
  endpoint shapes/verbs nobody specified. If this is meant to be a real service, that's the next
  real conversation to have.
- **No input validation on `Employee`/DTO fields** (non-blank `id`, well-formed `email`, etc.).
  Every current fixture is well-formed by construction and nothing in the spec calls for rejecting
  malformed *individual records* (as opposed to malformed *payloads*, which are already handled).
  Worth adding if this ever ingests real external data.
- **No dedicated/bounded executor for the concurrent load.** `CompletableFuture.supplyAsync`
  without an explicit executor uses the shared `ForkJoinPool.commonPool()`. Fine at today's scale
  (a handful of sources), but with many real external sources you'd want a dedicated bounded
  executor with a timeout, so one slow/hanging source can't starve the common pool or block the
  whole aggregate indefinitely.
- **The four original DAOs' hardcoded JSON** stayed as string concatenation rather than text
  blocks, as noted above — pure polish, explicitly deferred rather than mixed into this diff.
