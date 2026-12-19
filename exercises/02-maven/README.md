# Lesson 02 — Maven and dependency management

In [Lesson 01](../01-startup/README.md), you compiled one file with `javac`. Imagine adding a JSON library that needs two other libraries. How would another developer know which versions to download, where to put them, and how to build the same application?

Maven reads a **Project Object Model (POM)** from [pom.xml](pom.xml). It uses that description to resolve libraries, compile source files, run tests, and package the result. This exercise uses Java 17 and your command-line app so you can see what Maven contributes before adding Spring Boot.

## 1. Find the source

Start in the repository root.

```bash
cd exercises/02-maven
```

Run all remaining commands from this directory.

```text
02-maven/
├── pom.xml
├── src/main/java/com/fructum/todo/TodoApp.java
└── target/             generated during the build
```

Open [TodoApp.java](src/main/java/com/fructum/todo/TodoApp.java). The first line declares `package com.fructum.todo;`. The package gives the class its full name, `com.fructum.todo.TodoApp`. The directory path mirrors that package under Maven's source root, `src/main/java`. Tests go under `src/test/java`.

## 2. Read the POM

Find these values in [pom.xml](pom.xml).

| Element | Value | Purpose |
|---|---|---|
| `modelVersion` | `4.0.0` | Version of the POM format |
| `groupId` | `com.fructum` | Identifies the project group |
| `artifactId` | `todo-cli` | Names the module |
| `version` | `1.0.0-SNAPSHOT` | Marks a development version that can change |
| `maven.compiler.release` | `17` | Targets Java 17 language features, bytecode and APIs |

The group, artifact and version together identify the project as `com.fructum:todo-cli:1.0.0-SNAPSHOT`. Maven uses the same three fields to identify libraries.

**Prediction** With the default JAR packaging, Maven names the file `<artifactId>-<version>.jar`. What filename do you expect?

## 3. Build and run

Choose the route that fits your environment. Both use the same source file.

### With Maven

```bash
mvn -version
mvn clean package
java -cp target/todo-cli-1.0.0-SNAPSHOT.jar com.fructum.todo.TodoApp "Learn Maven"
```

The first build typically needs internet access to download build plugins. Maven caches downloaded artifacts in `~/.m2/repository` by default.

| Command | What happens in this project |
|---|---|
| `mvn clean` | Removes previous build output from `target/` |
| `mvn compile` | Compiles application code into `target/classes/` |
| `mvn test` | Compiles the code and runs unit tests if present |
| `mvn package` | Runs the earlier default lifecycle phases through testing and creates a JAR |

You can go straight to `mvn clean package`. The standard build has no tests yet.

### With the JDK alone, offline

```bash
mkdir -p target/classes
javac --release 17 -d target/classes src/main/java/com/fructum/todo/TodoApp.java
jar --create --file target/todo-cli-1.0.0-SNAPSHOT.jar -C target/classes .
java -cp target/todo-cli-1.0.0-SNAPSHOT.jar com.fructum.todo.TodoApp "Learn Maven"
```

These commands compile and package the app manually. They don't read the POM or resolve dependencies.

### Check the result

Both routes should print the same line.

```text
Task: Learn Maven
```

A JAR is a Java archive. Inspect it with the following command.

```bash
jar --list --file target/todo-cli-1.0.0-SNAPSHOT.jar
```

Look for `com/fructum/todo/TodoApp.class`. The `-cp` option puts the archive on the classpath, where Java looks for classes. We supply the full class name because this JAR has no default entry point configured.

### Create an executable JAR

After editing the source, recompile before packaging. The following commands create a separate archive so you can compare both launch methods.

```bash
javac --release 17 -d target/classes src/main/java/com/fructum/todo/TodoApp.java
jar --create --file target/todo-cli.jar --main-class com.fructum.todo.TodoApp -C target/classes .
java -jar target/todo-cli.jar "Learn Maven"
```

With `-cp`, you name the class on the command line. With `-jar`, Java reads the `Main-Class` entry in `META-INF/MANIFEST.MF`. The `--main-class` option writes that entry. The two archives are independent, so rebuilding one leaves the other unchanged.

### Read the Maven build log

Run `mvn clean package` followed by `mvn package`. Compare the compiler messages. The first command deletes `target/` and builds from scratch. The second can reuse compiled classes when the source is unchanged.

| Plugin goal | What it does here |
|---|---|
| `clean:clean` | Removes `target/`, including any manually created archives |
| `resources:resources` | Looks for `src/main/resources` and skips it if absent |
| `compiler:compile` | Compiles TodoApp with Java 17 |
| `resources:testResources` and `compiler:testCompile` | Prepare test resources and classes if present |
| `surefire:test` | Reports `No tests to run` because we haven't written tests yet |
| `jar:jar` | Packages compiled classes and metadata in `target/todo-cli-1.0.0-SNAPSHOT.jar` |

In `maven-compiler-plugin:3.13.0:compile`, the three parts identify the plugin, its version and the goal being executed. A phase tells Maven **when** to do work. A goal tells it **what** to run. The default JAR lifecycle supplies bindings for several plugins even when only the compiler plugin appears in our POM.

Try `mvn -o clean package` after a successful online build. The offline flag tells Maven to use locally available artifacts. Cleaning the project leaves `~/.m2/repository` intact.

## 4. Dependencies and plugins

The compiler plugin in the POM performs a build step. A dependency supplies code your application or tests can use. For example, this optional block would go inside `<project>` alongside `<build>` when we start writing tests.

```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.11.4</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

- **Direct dependency** — You declare JUnit in your POM.
- **Transitive dependency** — Maven also resolves libraries that JUnit declares, such as its API.
- **Test scope** — JUnit is available to test code and excluded from the application's normal compile and runtime classpaths.

Once Maven and repository access are available, run `mvn dependency:tree` before and after adding the block. Find `junit-jupiter-api` in the tree. Leave the block out for the offline exercise.

## 5. Your assignment

1. Build the starter once. Find the compiled class inside the archive.
2. Replace the indexed loop in this lesson's Java file with an enhanced `for` loop. Keep the early return.
3. Rebuild and run the following checks. Leave Lesson 01 unchanged.

```bash
java -cp target/todo-cli-1.0.0-SNAPSHOT.jar com.fructum.todo.TodoApp
java -cp target/todo-cli-1.0.0-SNAPSHOT.jar com.fructum.todo.TodoApp "Learn Maven" "Build a JAR"
```

Expected output across both runs

```text
No task provided
Task: Learn Maven
Task: Build a JAR
```

**Review questions**

1. If you change only `artifactId` to `task-cli`, what changes after `mvn clean package`? Does the Java package change?
2. Why can you run the app from the JAR even if the source file is elsewhere?
3. Why would a testing library use `test` scope?

## 6. Make Maven write the entry point

Add a second `<plugin>` inside the existing `<build><plugins>` in [pom.xml](pom.xml). Use group ID `org.apache.maven.plugins`, artifact ID `maven-jar-plugin` and version `2.4` to match the plugin already cached for this exercise. Inside that plugin, nest `<configuration>` → `<archive>` → `<manifest>` → `<mainClass>`. Set the innermost value to the fully qualified class name.

```bash
mvn -o clean package
java -jar target/todo-cli-1.0.0-SNAPSHOT.jar "Learn Maven"
```

Expect `Task: Learn Maven`. If Java reports a missing main manifest attribute, inspect the generated manifest and check the XML nesting.
