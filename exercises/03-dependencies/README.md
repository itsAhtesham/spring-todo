# Lesson 03 — Your first Maven dependency

The CLI currently prints whitespace exactly as typed. Clean up each title and skip blank ones using Apache Commons Lang. Work in this copy so [Lesson 02](../02-maven/README.md) stays runnable.

## 1. Declare a library

Open [pom.xml](pom.xml). Insert this block immediately before `<build>`, directly under `<project>`.

```xml
<dependencies>
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
        <version>3.1</version>
    </dependency>
</dependencies>
```

This older version is already cached on this machine, so we can do the exercise offline. A cached JAR becomes available to your application when Maven includes it on the project's classpath. Here you declare it directly. A library Maven brings in through another dependency is called a **transitive dependency**.

## 2. Use the library

In [TodoApp.java](src/main/java/com/fructum/todo/TodoApp.java), add this import after the package declaration.

```java
import org.apache.commons.lang3.StringUtils;
```

Inside the enhanced loop, store the result of `StringUtils.normalizeSpace(arg)` in a local variable. It trims leading and trailing spaces and collapses runs of spaces. Skip empty results with `continue`. Print each remaining title with the existing prefix. Keep the early return for zero arguments.

## 3. Build and verify

From the project root, run these commands.

```bash
cd exercises/03-dependencies
mvn -o clean package
java -cp "target/classes:$HOME/.m2/repository/org/apache/commons/commons-lang3/3.1/commons-lang3-3.1.jar" \
  com.fructum.todo.TodoApp "  Learn   Maven  " "   " "Build APIs"
```

Expected output

```text
Task: Learn Maven
Task: Build APIs
```

## 4. Investigate the classpath

Try this from the same directory after completing the exercise.

```bash
java -jar target/todo-cli-1.0.0-SNAPSHOT.jar "Learn Maven"
```

Expect `NoClassDefFoundError` for `StringUtils`. The manifest still identifies the main class. The default JAR plugin packages your classes and resources, leaving external libraries separate. The earlier `-cp` command tells Java where to find both.

## 5. Experiment with scope

The default scope is `compile`. Temporarily add `<scope>test</scope>` inside the dependency and run `mvn -o clean compile`. Why can Maven no longer compile the import under `src/main/java`? Remove the scope and rebuild when finished.

| Scope | Example use |
|---|---|
| compile | A library imported by application code |
| test | JUnit for test code |
| runtime | A JDBC driver loaded at runtime when code uses the JDBC API |
| provided | An API supplied at runtime by an external container |
