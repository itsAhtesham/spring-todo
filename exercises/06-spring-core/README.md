# Lesson 06 — Your first Spring container

In [Lesson 05](../05-dependency-injection/README.md), main selected the output and passed it into TaskService. This time Spring connects the objects. The same service and output classes still work in plain Java.

## 1. Run the starter

From the project root, use Java 17 and Maven with Maven Central access on the first run.

```bash
cd exercises/06-spring-core
bash run.sh "  Learn   Spring  " "  " "Build APIs"
```

Expected application output

```text
Task: Learn Spring
Task: Build APIs
```

[run.sh](run.sh) compiles the app, asks Maven to write the dependency classpath to `target/classpath.txt`, and passes it to Java. Inspect the transitive libraries with `tr ':' '\n' < target/classpath.txt`. The [POM](pom.xml) declares only Spring Context as a direct application dependency.

## 2. Follow the objects

1. [TodoApp](src/main/java/com/fructum/todo/TodoApp.java) creates an annotation-based application context from AppConfig. With no arguments the CLI returns before opening a context.
2. [AppConfig](src/main/java/com/fructum/todo/AppConfig.java) uses `@Configuration` to group bean definitions. A **bean** is an object managed by Spring. Each `@Bean` method tells Spring how to create one.
3. The `taskService(TaskOutput output)` parameter requests an object by type. Spring finds the one matching bean, calls the factory method with it, and manages the returned service. The method passes the object to the same constructor you wrote in Lesson 05.
4. `getBean(TaskService.class)` retrieves the service. With the default singleton scope, two lookups of that bean in this context return the same object. Try printing `service == context.getBean(TaskService.class)` inside the try block.
5. Java's try-with-resources closes the context when the block exits. Spring then runs registered destruction callbacks for managed singletons.

The factory methods use parameters to request dependencies, so we can disable interception of direct method calls with `proxyBeanMethods = false`. Avoid directly calling `taskOutput()` from the other factory method here. That would construct a separate object.

### Compare two contexts

After running the starter, run the commands below before and after the assignment. The [container check](checks/ContainerCheck.java) compares two lookups in one context with a lookup from a second context. Expect `true` and then `false`. Watch how the output bean name changes from the factory method name to the class name with a lowercase initial.

## 3. Assignment — Switch to component scanning

Keep the behavior and change how the beans are registered.

- Add `@Component` to [ConsoleTaskOutput](src/main/java/com/fructum/todo/ConsoleTaskOutput.java) and `@Service` to [TaskService](src/main/java/com/fructum/todo/TaskService.java). Both annotations live in `org.springframework.stereotype`. Service is a specialized component annotation that communicates the class's role.
- Keep `@Configuration` on AppConfig. Add `@ComponentScan` from `org.springframework.context.annotation`. By default it scans the configuration class's package and its subpackages.
- Remove both factory methods and the unused Bean import. Keep TodoApp and the TaskService constructor unchanged. Spring can use the sole constructor without `@Autowired`.
- Repeat the run command. Then check that plain constructor injection still works from this lesson directory.

```bash
cp_path="target/classes:$(cat target/classpath.txt)"
javac -cp "$cp_path" -d target/checks checks/*.java
java -cp "target/checks:$cp_path" com.fructum.todo.ContainerCheck
java -cp "target/checks:$cp_path" com.fructum.todo.InjectionCheck
```

Expect `Constructor injection verified`. This check creates services directly. The CLI run exercises Spring registration.

**Review question** If you remove only `@Component` from ConsoleTaskOutput after the refactor, which constructor parameter will Spring be unable to supply?

## 4. Resolve two matching beans

With both output classes registered, the starter commands above reproduce the ambiguity until you choose an output. Run `bash run.sh "Learn Spring"` after each change.

1. Find the deepest `Caused by` in the stack trace. Both beans implement the interface required by parameter 0 of TaskService.
2. Add `@Primary` from `org.springframework.context.annotation` to ConsoleTaskOutput alongside `@Component`. Expect `Task: Learn Spring`.
3. Keep the primary bean. Add `@Qualifier("fileTaskOutput")` from `org.springframework.beans.factory.annotation` directly before the constructor parameter type in TaskService. Expect `Writing to file: Learn Spring`. This implementation only prints a message.
4. Remove only `@Primary` and repeat. Why does the qualified constructor still work?

The container check lists all candidates. Use the message printed by the service to identify which output it received.

## 5. Where Spring Boot fits

Spring Framework supplies the container. Spring Boot builds on it with auto-configuration and conventions for starting and packaging applications. This CLI uses Spring Framework directly, with no web server.

See Spring's [Java configuration guide](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html) and [constructor injection examples](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).
