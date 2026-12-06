# Spring Notes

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
 