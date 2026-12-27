# Spring Notes

# Spring Notes

## Index
- [Exercise 1: IoC and Dependency Injection](#ex1)
- [Exercise 2: REST CRUD](#ex2)
- [Exercise 3: Spring Data JPA](#ex3)
---
<a id="ex1"></a>
## Exercise 1: IoC and Dependency Injection (6 Dec 2026)

### What I built
- `GreetingService` interface with one method, `greet(String name)`.
- `FormalGreetingService` and `CasualGreetingService`, each with `@Service` and its own `@Profile`.
- `GreetingController` that receives the service through its constructor and exposes `GET /greet?name=...`.
- A property `greeting.suffix` read with `@Value`, and a `@PostConstruct` log line.
- Switching behaviour only by changing `spring.profiles.active` in `application.properties`. The controller code never changes.

### Answers to the five questions

**1. What does the IoC container do at startup?**
It reads the configuration (component scan, `@Configuration` classes, annotations), creates the beans, works out each bean's dependencies by type, injects them, runs lifecycle callbacks such as `@PostConstruct`, and manages the beans until shutdown. I create no objects with `new`. Spring does it and hands them over (inversion of control).

**2. How can a dependency be injected? Which one do I use?**
Constructor, setter or field injection. I use **constructor injection**:
- Fields can be `final`, so the object is never half-built.
- Required dependencies are enforced. The app fails at startup if one is missing.
- Unit tests can use plain `new` with a mock, with no Spring involved.
- Circular dependencies fail fast.

**3. What is the default bean scope?**
**Singleton.** One shared instance per container, created at startup and given to every class that injects it. So a singleton bean must not hold per-request or per-user mutable state, because many threads share it. Other scopes: prototype (new instance each time), request, session.

**4. What does `@SpringBootApplication` combine?**
`@SpringBootConfiguration` (a `@Configuration`), `@EnableAutoConfiguration` and `@ComponentScan`.

**5. How do I choose between two implementations of one interface?**
- `@Primary` marks the default choice.
- `@Qualifier("name")` picks a specific bean at the injection point, and wins over `@Primary`.
- `@Profile` is different. It decides which beans *exist* at all, so only one `GreetingService` was ever in the container in my exercise.
- Injecting `List<GreetingService>` or `Map<String, GreetingService>` gives me all of them.

### Bean lifecycle order I saw in the log
instantiate bean, inject dependencies, `@PostConstruct` runs, app ready (`Started ...`), and on shutdown `@PreDestroy`.
The `>>>` line from `@PostConstruct` appears *before* the `Started` line, so beans are created at startup, not on the first request.

### Real errors I hit

**Missing bean**
- `UnsatisfiedDependencyException`, caused by `NoSuchBeanDefinitionException`.
- Key line: `Parameter 0 of constructor in GreetingController required a bean of type GreetingService that could not be found.`
- Cause: no profile was active, so both `@Profile` services were switched off.
- Fix: `spring.profiles.active=formal`. The log line `The following 1 profile is active: "formal"` confirms it.

### Break-it log
Fill in the "Actual" column from your own run. The "Expected" column is what I'd expect, so confirm it.

| Experiment | Expected exception | Actual key line | What it taught me |
| --- | --- | --- | --- |
| Remove both `@Profile` annotations | `NoUniqueBeanDefinitionException` (two beans match one type) | | |
| Fix it with `@Primary` | Starts normally | | |
| Fix it with `@Qualifier` | Starts normally | | |
| Remove `@Service` from the active implementation | `NoSuchBeanDefinitionException` | | |
| Delete `greeting.suffix` from properties | Could not resolve placeholder `greeting.suffix` | | |
| Two classes inject each other via constructors | `BeanCurrentlyInCreationException` (circular dependency) | | |
| Switch the controller to field injection | Works, but now the field can't be `final` and it's harder to test | | |

### Interview one-liners
- IoC means the framework creates and wires objects instead of my code doing it. DI is how the dependencies arrive.
- Constructor injection makes dependencies explicit, immutable and easy to test.
- Singleton is the default scope, so beans must be stateless or thread-safe.
- Auto-configuration configures beans based on what is on the classpath and in the properties.
- `@Profile` controls which beans exist. `@Primary` and `@Qualifier` choose between beans that do exist.

## Startup and request flow (Exercise 1)

### At startup
1. `main()` calls `SpringApplication.run`, which creates the container (`ApplicationContext`).
2. Spring loads configuration. `application.properties` is read first, then the profile file for the active profile (`application-formal.properties`), which overrides matching keys. Environment variables and command-line arguments override both.
3. Component scan (started by `@SpringBootApplication`) finds the `@Service` and `@RestController` classes. `@Profile` filters them, so only `FormalGreetingService` becomes a bean and `CasualGreetingService` is skipped.
4. `@ConfigurationPropertiesScan` finds the `GreetingProperties` record and binds `greeting.suffix` into it. `@Validated` with `@NotBlank` fails startup if the value is missing.
5. Spring works out dependencies by type and builds beans in the order needed. `GreetingController` needs a `GreetingService` (`FormalGreetingService`), which needs `GreetingProperties`. So the properties record is created first, and each dependency is passed in through the constructor.
6. `@PostConstruct` runs once each bean is built, so the `>>>` line appears in the log.
7. Tomcat starts and the log prints `Started ...`.

### On a request: `GET /greet?name=Anmol`
`DispatcherServlet` receives the request and `@GetMapping("/greet")` routes it to the controller. `@RequestParam` binds `name`. The controller calls `greetingService.greet(name)` on the single shared instance, and the returned string becomes the response body.

### What each experiment showed

| Experiment | What happened | Lesson |
| --- | --- | --- |
| No active profile | `NoSuchBeanDefinitionException`: no `GreetingService` bean existed | `@Profile` decides which beans exist at all |
| Counter in a singleton | The count kept climbing across refreshes | One shared instance serves every request, so beans must be stateless or thread-safe |
| Prototype bean injected into a singleton | Still one instance | The singleton asked Spring only once, at startup. Use `ObjectProvider` (or `@Lookup`, or a scoped proxy) to get a fresh bean each time |
| `@ConfigurationProperties` record | Typed, validated settings in one place | Use it for groups of settings. Use `@Value` for one-off values |
| Profile-specific properties files | The profile file overrode the base file | More specific configuration wins |

### Main idea
I declare what I need, and Spring decides what to create and how to connect it, based on the classpath, the active profiles and the properties.

<a id="ex2"></a>
## Exercise 2: REST CRUD with no database (6 Dec 2026)

### What I built
An `Account` API in the `rest` package, backed by an in-memory `ConcurrentHashMap`. No database yet.

| Class | Job |
| --- | --- |
| `Account` | Internal model: `id`, `holderName`, `balance` (`BigDecimal`), `status` |
| `AccountStatus` | Enum: `ACTIVE`, `CLOSED` |
| `CreateAccountRequest`, `UpdateAccountRequest` | Incoming JSON, with validation annotations |
| `AccountResponse` | Outgoing JSON, the public contract |
| `AccountRepository` | In-memory store, `AtomicLong` for ids |
| `AccountService` | Business logic, mapping to responses, throws `AccountNotFoundException` |
| `AccountController` | Translates HTTP to service calls. No business logic |
| `RestExceptionHandler` | `@RestControllerAdvice`, turns exceptions into JSON errors |
| `ErrorResponse` | Same error shape for every failure: status, message, timestamp |

### Endpoints and status codes

| Request | Success | Failure |
| --- | --- | --- |
| `POST /accounts` | 201 with a `Location` header | 400 if validation fails |
| `GET /accounts/{id}` | 200 | 404 if the id is unknown |
| `GET /accounts` | 200 | none |
| `PUT /accounts/{id}` | 200 | 400 invalid body, 404 unknown id |
| `DELETE /accounts/{id}` | 204, no body | 404 unknown id |

### Answers to the questions

**1. `@RestController` vs `@Controller`**
`@RestController` is `@Controller` plus `@ResponseBody`. Return values are written straight to the response body (as JSON here), not treated as view names.

**2. Why separate request and response objects from `Account`?**
`Account` is the internal model, and the request and response objects are the public contract. If I add an internal field, change how data is stored, or rename something, clients don't notice. It also stops me leaking fields I never meant to expose, and stops clients from setting fields like `id` or `status`.

**3. Which status code for create, update, delete and not-found, and why?**
- Create: **201 Created**, plus a `Location` header pointing at the new resource, because something new now exists and the client can fetch it.
- Update: **200 OK**, returning the updated resource.
- Delete: **204 No Content**, because the action succeeded and there is nothing to return.
- Not found: **404**, because the client asked for something that doesn't exist.

**4. How does `@RestControllerAdvice` keep error handling out of the controller?**
The service throws a specific exception, and it travels out of the controller without a try/catch. Spring routes it to the matching `@ExceptionHandler` method in the advice class, which builds the HTTP status and JSON body. Controllers stay focused on the happy path, and every error has one consistent shape.

**PUT vs PATCH:** I implemented PUT, which replaces the full representation (`holderName` and `balance`). PATCH would update only the fields that are sent.

### Design points I should be able to explain
- **`BigDecimal` for money, never `double`.** Binary floating point can't represent values like 0.1 exactly, so rounding errors creep in.
- **The id comes from the repository, not the client.** Clients must not choose their own ids.
- **The controller never sees `Account`.** Only requests and responses cross its boundary.
- **The service has no HTTP types.** Status codes belong to the controller and the advice class.
- **`@Valid` is what triggers the validation annotations.** Without it, `@NotBlank` and the others do nothing. `@PositiveOrZero` lets `null` through, so `@NotNull` is needed as well.
- **Concurrency limit:** `ConcurrentHashMap` protects the map, but not the `Account` objects inside it. Two concurrent updates to the same account could interleave. A real database solves this with transactions and optimistic locking (a version column), which I'll meet in the JPA weeks.

### Before and after

| Case | Before the advice class | After |
| --- | --- | --- |
| Unknown id | _(fill in, I expected a 500)_ | 404 with a JSON error body |
| Invalid body | _(fill in, Spring's default 400 body)_ | 400 with a readable message |

My actual validation responses after adding the handler:

```json
{
    "status": 400,
    "message": "holderName: must not be blank; balance: must be greater than or equal to 0",
    "timeStamp": "2026-12-06T13:41:59.294191500Z"
}
```
```json
{
    "status": 400,
    "message": "balance: must not be null",
    "timeStamp": "2026-12-06T13:42:59.393757Z"
}
```
The second one shows why `@NotNull` is needed next to `@PositiveOrZero`.

### Real mistakes I made and fixed
- Wrong paths: a missing `}` in `"/{id"`, a `PUT` mapping on the list endpoint, and paths repeating `/accounts` after the class-level `@RequestMapping`. REST paths are nouns, and the HTTP method is the verb.
- `delete` ignored the boolean the repository returned, so an unknown id returned 204. Now it throws `AccountNotFoundException`.
- Create returned 200 with no `Location` header. Now it returns 201 with one.
- `@Valid` was missing on the update body.
- A private `nextId()` couldn't be called from the service. It's `public` now.
- Package named `REST` instead of `rest`. Java packages are lowercase.

### Interview one-liners
- A controller translates between HTTP and the service. Business logic stays in the service.
- Create returns 201 plus a `Location` header. Delete returns 204.
- DTOs decouple the public contract from the internal model.
- A `@RestControllerAdvice` gives every error one consistent shape without try/catch in controllers.
- Use `BigDecimal` for money.


<a id="ex3"></a>
## Exercise 3: Spring Data JPA with Postgres (27 Dec 2026)

### What I built
- Postgres 16 in Docker (`docker-compose.yml`), connected through `spring.datasource.*` in `application.properties`.
- `Account` turned into a JPA `@Entity`: `@Id`, `@GeneratedValue(strategy = IDENTITY)`, `@Enumerated(EnumType.STRING)` on `status`, and a protected no-arg constructor.
- `AccountRepository` became `interface ... extends JpaRepository<Account, Long>`. The in-memory map and `nextId()` are gone.
- Service changes: the database assigns the id, and `deleteById` returns `void`, so I call `existsById` first and throw `AccountNotFoundException`.
- Built side by side in a new `restjpa` package (beans renamed `Jpa...`, path `/jpa/accounts`, advice limited with `basePackages`) so the in-memory version still runs.
- The controller and error handling needed almost no change, which is the point of the layers.

### Answers
**What does `@Entity` do?** It marks the class as persistent. Hibernate maps the class to a table and its fields to columns. It needs an `@Id` and a no-arg constructor.

**What does `JpaRepository` give me for free?** CRUD methods (`save`, `findById`, `findAll`, `deleteById`, `existsById`, `count`), paging and sorting, and derived queries from method names such as `findByHolderName`. I write only the interface, and Spring generates the implementation at startup.

**`ddl-auto` values**

| Value | Effect |
| --- | --- |
| `none` | Does nothing to the schema |
| `validate` | Checks the schema matches the entities, fails at startup if not |
| `update` | Adds missing tables and columns, never drops or renames |
| `create` | Drops and recreates the schema at startup |
| `create-drop` | Like `create`, and drops the schema at shutdown |

Production should use `none` or `validate`, with schema changes made through migrations (Flyway or Liquibase). `update` is fine for practice but unpredictable on real data.

**Why `EnumType.STRING`?** The default, `ORDINAL`, stores the enum's position. Reordering or inserting constants would silently change the meaning of old rows. `STRING` stores the name (`ACTIVE`), which is readable and stable.

**Why did `Asia/Calcutta` fail?** The pgjdbc driver sends the JVM's default timezone when it connects. `Asia/Calcutta` is a legacy alias, and the Postgres image only accepts the canonical `Asia/Kolkata`. Fix: run the JVM with `-Duser.timezone=Asia/Kolkata` (VM options), or call `TimeZone.setDefault(...)` first in `main`.

### Errors I hit and broke on purpose

| Case | What I saw | Lesson |
| --- | --- | --- |
| Timezone | `FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"`, then `HHH100046` | The JVM zone is sent to the database. Use the canonical zone name |
| Wrong password | `password authentication failed for user "practice"` | Read the `Caused by` at the bottom, because Hibernate wraps the driver error |
| Container stopped | `Unable to create requested service ...` | Hibernate's wrapper message. The root cause is the connection being refused, so check `docker ps` and the `Caused by` lines |
| `ddl-auto=validate` on an empty database | _(not run; expected a schema-validation failure for the missing table)_ | `validate` protects production from schema drift |
| Unknown id | 404 with my JSON error body | The service still throws `AccountNotFoundException` and the advice class handles it, so nothing changed for the client |

### How to read the SQL
`spring.jpa.show-sql=true` prints `Hibernate: ...` lines in the Run panel. Values show as `?`. For bound values, set `logging.level.org.hibernate.orm.jdbc.bind=trace`. Inspect the data with `docker compose exec db psql -U practice -d practice`.

### Interview one-liners
- JPA is the specification, Hibernate is the implementation, and Spring Data JPA removes the repository boilerplate.
- A Spring Data repository is an interface, and Spring generates the implementation.
- Use `EnumType.STRING`, never `ORDINAL`.
- `ddl-auto=update` is for practice, and production uses migrations with `none` or `validate`.
- Data survives a restart because it lives in the database and not in the JVM.

### Still to do
- Run the `validate` experiment and fill in the real message.
- Next topics: entity relationships, lazy vs eager loading, the N+1 problem, and `@Transactional`.

[Back to index](#index)

 
