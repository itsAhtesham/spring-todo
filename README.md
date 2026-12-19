# Spring Todo

The backend lives at the repository root. The earlier projects under [exercises](exercises/) are independent. Start with [Lesson 07](exercises/07-spring-core/README.md) for the last Spring Core experiments or see the [learning log](LEARNING.md).

## Lesson 08 — Start Spring Boot

The current backend uses Java 17, Maven 3.6.3 or newer, Docker and Compose. From the repository root, start PostgreSQL, build and launch the API.

```bash
docker compose up -d --wait db
mvn package
java -jar target/spring-todo-0.0.1-SNAPSHOT.jar --server.address=127.0.0.1 --server.port=8081
```

If the server is already running, skip to the request below. The launch command overrides the default HTTP port of 8080. Stop a foreground server with Ctrl+C. Use `docker compose stop db` to stop the local database and keep its volume.

Read these three files in order.

1. [pom.xml](pom.xml) uses the Boot parent to manage dependency versions. The Web MVC starter brings in Spring MVC, JSON support and embedded Tomcat. The Boot plugin builds an executable JAR.
2. [TodoApplication.java](src/main/java/com/fructum/todo/TodoApplication.java) starts the application context. `@SpringBootApplication` combines configuration, auto-configuration and component scanning. The task package sits below this class so Spring discovers its controller.
3. [application.yml](src/main/resources/application.yml) sets the application name and port. Boot starts the web server and keeps the context alive across requests.

Compare the manifest with Lesson 04 using `unzip -p target/spring-todo-0.0.1-SNAPSHOT.jar META-INF/MANIFEST.MF`. Which class starts first? Where does the manifest name your application?

## Lesson 09 — Follow an HTTP request

```bash
curl -i http://127.0.0.1:8081/api/v1/tasks
```

Expect HTTP 200 and a JSON array. An empty database returns `[]`. [TaskController](src/main/java/com/fructum/todo/task/TaskController.java) maps the path with `@RequestMapping` and the HTTP method with `@GetMapping`. With `@RestController`, Spring MVC writes the returned list into the response body. The current PostgreSQL store survives application restarts.

Run `mvn test` to execute [the HTTP test](src/test/java/com/fructum/todo/TaskApiTest.java) against a fresh server on a random port.

### What happens between the browser and the controller?

1. Embedded Tomcat accepts the HTTP connection on port 8081.
2. Spring MVC's DispatcherServlet asks its handler mappings which method handles the HTTP verb and path. For this GET request, it finds TaskController.list().
3. The method returns an empty Java list. A JSON message converter uses Jackson to serialize that list into the response body as `[]`.

The Lesson 09 starter returned an empty list. To see what a future nonempty response could contain, consider `new Task(1L, "Learn Spring", false)`. A list containing that record would serialize as follows.

```json
[{"id":1,"title":"Learn Spring","completed":false}]
```

Inspect [Task.java](src/main/java/com/fructum/todo/task/Task.java), then run `javap -classpath target/classes com.fructum.todo.task.Task` after building. Find the generated constructor, accessors (`id()`, `title()`, `completed()`), and the methods for equality, hashing and printing.

## Assignment 09.1 — Introduce a task service (completed)

Keep the HTTP contract unchanged while moving task retrieval into a service.

1. Create [TaskService](src/main/java/com/fructum/todo/task/TaskService.java) in `com.fructum.todo.task` and annotate it with `@Service`.
2. Implement `public List<Task> getAllTasks()`. Return `List.of()` until the next lesson introduces storage.
3. Give [TaskController](src/main/java/com/fructum/todo/task/TaskController.java) a `private final TaskService` field. Accept the service in its constructor and assign it to the field.
4. Have `list()` return `taskService.getAllTasks()`. Leave the route and HTTP method unchanged.
5. Verify that `GET /api/v1/tasks` still returns HTTP 200 with the JSON body `[]`.

Use `mvn test` from the root. An HTTP test passing confirms the response still works. Also check that the controller now delegates to the service, since the same response can be produced without the refactor.

## Lesson 10 — Task CRUD

The original in-memory exercise used a LinkedHashMap. These endpoints now run against PostgreSQL.

```bash
curl -i http://127.0.0.1:8081/api/v1/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn Spring"}'
curl -i http://127.0.0.1:8081/api/v1/tasks
```

1. Spring MVC reads the JSON body into [CreateTaskRequest](src/main/java/com/fructum/todo/task/CreateTaskRequest.java). The client supplies only the title. The controller rejects missing or blank titles with HTTP 400.
2. [TaskService](src/main/java/com/fructum/todo/task/TaskService.java) saves a new task through Spring Data JPA. PostgreSQL generates the ID.
3. The controller returns HTTP 201 and a Location header. GET lists tasks in ascending ID order.

### Task API

Use the base path `/api/v1/tasks`. IDs are generated by the server.

| Method | Path suffix | JSON example | Success |
|---|---|---|---|
| POST | collection | `{"title":"Learn Spring"}` | 201 with task and Location header |
| GET | collection | | 200 with ordered list |
| GET | /{id} | | 200 with task |
| PUT | /{id} | `{"title":"Build API","completed":true}` | 200 with replacement |
| PATCH | /{id} | `{"completed":false}` | 200 with updated task |
| DELETE | /{id} | | 204 with no body |

PUT requires both fields. PATCH requires at least one non-null field and treats null as omitted. A blank title returns 400. A valid request targeting a missing task returns 404, including a repeated delete.

The update DTO uses boxed `Boolean` so an omitted completion flag is distinguishable from an explicit `false`. Updating replaces the immutable Task record under the same ID. The service raises `TaskNotFoundException` for a missing task. The global handler maps it to HTTP 404.

Run `mvn test` for the [create and list tests](src/test/java/com/fructum/todo/TaskApiTest.java) and [CRUD lifecycle test](src/test/java/com/fructum/todo/TaskCrudTest.java). Each test server uses a temporary port.

## Lessons 11–12 — Bean Validation and global exception handling

Spring MVC deserializes JSON and validates each `@Valid @RequestBody` before invoking the controller. Compare the three input records.

| Request | Rules |
|---|---|
| [POST](src/main/java/com/fructum/todo/task/CreateTaskRequest.java) | A nonblank title of at most 255 characters, measured before trimming |
| [PUT](src/main/java/com/fructum/todo/task/UpdateTaskRequest.java) | Same title rule and a required completion flag |
| [PATCH](src/main/java/com/fructum/todo/task/PatchTaskRequest.java) | At least one non-null change. Supplied titles follow the same length and whitespace rules. |

`@NotNull Boolean` accepts false while detecting a missing value. PATCH uses `@AssertTrue` to check the combination of fields. Requests with invalid bodies fail before the service looks up the target ID.

[ApiExceptionHandler](src/main/java/com/fructum/todo/ApiExceptionHandler.java) extends Spring MVC's ResponseEntityExceptionHandler. Its validation override adds field messages to a ProblemDetail. Its exception handler maps a missing task to 404. Spring handles malformed JSON and invalid path conversions through the inherited methods.

Try these requests against the server on port 8081.

```bash
curl -i -X PUT http://127.0.0.1:8081/api/v1/tasks/999 -H 'Content-Type: application/json' -d '{}'
curl -i http://127.0.0.1:8081/api/v1/tasks/999
```

The first returns 400 with `errors.title` and `errors.completed`. The second returns 404 if task 999 is absent. Both use `application/problem+json`.

## Lesson 13 — PostgreSQL and persistence

[Compose](compose.yml) runs PostgreSQL 16 on `127.0.0.1:55432`. The local database is `spring_todo` and the user is `todo`. The password default is for local exercises only. Set `TODO_DB_PASSWORD` and `TODO_DB_PORT` in the same shell before first initialization to override the defaults. Changing the variable later does not change a password already stored in the volume.

### Follow an update

1. [Flyway migration V1](src/main/resources/db/migration/V1__create_tasks.sql) creates the table on first startup. Hibernate checks the mapping with `ddl-auto: validate`. For a schema change, add a new numbered migration.
2. Spring creates an implementation of [TaskRepository](src/main/java/com/fructum/todo/task/TaskRepository.java). Spring Data derives the list query from the method name. The update query uses JPQL, which names the Java entity and fields.
3. Spring begins a write transaction around `TaskService.update`. The repository obtains a row lock so concurrent edits to the same task wait for each other. HikariCP provides pooled JDBC connections, capped at five in this exercise.
4. Hibernate tracks the [managed entity](src/main/java/com/fructum/todo/task/TaskEntity.java). Changing it inside the transaction lets Hibernate detect changes and flush an UPDATE at commit without a second save call.
5. The service returns a Task record for JSON serialization. The persistence context ends at the transaction boundary with Open Session in View disabled.

### Inspect the database

```bash
docker compose exec db psql -U todo -d spring_todo -c 'SELECT version, description, success FROM flyway_schema_history;'
docker compose exec db psql -U todo -d spring_todo -c 'SELECT * FROM tasks ORDER BY id;'
```

Create a task, restart just the Java process, then GET the ID returned in the Location header. PostgreSQL does not reuse IDs just because a row was deleted.

Run `mvn test` with Docker running. [PostgresTestConfig](src/test/java/com/fructum/todo/PostgresTestConfig.java) uses a disposable database via Testcontainers and Spring Boot's `@ServiceConnection`, separate from the Compose database.
