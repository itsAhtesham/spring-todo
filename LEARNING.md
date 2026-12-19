# Spring Todo learning log

## Phase 1 — Running Java

[Phase 01 — Understanding Java](exercises/01-startup/README.md)

- [x] Check the local toolchain. OpenJDK 17 includes java, javac and javap.
- [x] Compile TodoApp and run it with and without a task title.
- [x] Read command-line arguments and handle an empty array.
- [x] Refactor the indexed loop into an enhanced for loop in Exercise 2.
- [ ] Explain the difference between javac and java.
- [ ] Set up Java 21 and the Maven Wrapper for the Spring Boot project.
- [ ] Read pom.xml and run the first Spring Boot application.

### Exercise 1

From the project root, run these commands.

```sh
cd exercises/01-startup
javac TodoApp.java
java TodoApp
java TodoApp "Learn Spring Boot"
javap -c TodoApp
```

Recompile after editing and check that each argument produces one task.

| Command | Expected output |
| --- | --- |
| `java TodoApp` | `No task provided` |
| `java TodoApp "Learn Spring Boot"` | `Task: Learn Spring Boot` |

Try `java TodoApp "Learn Java" "Learn Spring Boot" "Learn PostgreSQL"`. Expect three lines, each starting with `Task: `.

**Review question** What happens if you change the source and run `java TodoApp` before recompiling? Explain which file the JVM loads.

### Exercise 2

[Maven and dependency management](exercises/02-maven/README.md)

- [ ] Identify the project coordinates in the POM.
- [x] Build the JAR and locate TodoApp.class inside it.
- [x] Use an enhanced for loop and verify both runs.
- [x] Verify zero, one and multiple tasks using both the class directory and an executable JAR.
- [x] Verify Maven 3.6.3 with Java 17 and run a clean offline build.
- [x] Configure Maven to generate an executable JAR and verify it with `java -jar`.
- [ ] Compare the dependency tree before and after adding JUnit.

### Exercise 3

[Your first Maven dependency](exercises/03-dependencies/README.md)

- [x] Declare Commons Lang and normalize task titles.
- [x] Compare launching with an explicit classpath and launching the plain JAR.
- [ ] Explain why test scope changes compilation of application code.

### Exercise 4

[Thin JAR vs fat JAR](exercises/04-packaging/README.md)

- [x] Trace where the JVM loads StringUtils in each working launch.
- [ ] Explain why a blank argument behaves differently from zero arguments in the thin JAR.

## Phase 2 — Spring fundamentals

### Exercise 5

[Inversion of control and constructor injection](exercises/05-dependency-injection/README.md)

- [x] Move output creation from TaskService to TodoApp.
- [x] Verify the console behavior and run the recording output check.
- [ ] Explain how Spring can take over object creation.

### Exercise 6

[Your first Spring container](exercises/06-spring-core/README.md)

- [x] Run the Spring Context starter and trace the TaskOutput dependency.
- [x] Compare two lookups of the same singleton bean.
- [x] Verify component scanning, container behavior and constructor injection.
- [x] Remove the two unused factory methods from AppConfig.
- [x] Reproduce the ambiguous TaskOutput constructor dependency.
- [ ] Compare a primary console bean with a qualified file output.
- [x] Inject a list of TaskOutput beans and verify that both receive each nonblank title.

### [Lesson 07 — Map injection, scopes and lifecycle](exercises/07-spring-core/README.md)

- [x] Verify console, simulated file and unknown destinations.
- [x] Compare singleton and prototype lookups and observe both lifecycle callbacks.

## Phase 3 — [Spring Todo backend](README.md)

- [x] Lesson 08 — Package and launch the root Spring Boot application with Java 17.
- [x] Lesson 09 — Verify the empty task list over HTTP and with an integration test.
- [x] Assignment 09.1 — Inject TaskService into TaskController and verify the empty task response.
- [x] Lesson 10 — Create and list in-memory tasks and reject blank titles.
- [x] [Lesson 10 CRUD](README.md#task-api) — Verify lookup, full and partial updates, deletion and HTTP errors.
- [x] Lesson 11 — Validate POST, PUT and PATCH request records with Jakarta Bean Validation.
- [x] Lesson 12 — Handle validation errors and missing tasks globally with Spring ProblemDetail.

## Phase 4 — [Database persistence](README.md#lesson-13--postgresql-and-persistence)

- [x] Start PostgreSQL 16 with Compose and configure a HikariCP connection pool.
- [x] Apply Flyway V1 and validate the Hibernate mapping.
- [x] Replace the map with a Spring Data JPA repository and transactional CRUD.
- [x] Run HTTP integration tests against Testcontainers and verify persistence after a restart.
