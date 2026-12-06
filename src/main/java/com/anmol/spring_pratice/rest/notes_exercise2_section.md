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
The second one shows why `@NotNull` is needed next to `@PositiveOrZero`. The key is `timeStamp` because that's the record component name. The convention is `timestamp`, so rename it before anything depends on it.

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

### Still to do
- Fill in the "before" column from a run without the advice class.
- Rename `timeStamp` to `timestamp` in `ErrorResponse`.
- Write tests for the controller and service (week 6-7).
- Replace the in-memory repository with Spring Data JPA (next).
