# Lesson 05 — Inversion of control and constructor injection

Our CLI prints tasks. A test needs to capture those same titles in a list. Can we change where the titles go without touching the rules for cleaning them?

## 1. Run the starter

From the repository root, run these commands with Java 17 and the Maven cache from earlier lessons.

```bash
cd exercises/05-dependency-injection
mvn -o clean package
java -jar target/todo-di-1.0.0-SNAPSHOT.jar "  Learn   Spring " " " "Build APIs"
```

Expect these two lines before and after the refactor.

```text
Task: Learn Spring
Task: Build APIs
```

This exercise uses Java's built-in string methods for the sample inputs so the JAR runs without external libraries.

## 2. Follow one title through the program

| File | Responsibility |
|---|---|
| [TodoApp.java](src/main/java/com/fructum/todo/TodoApp.java) | Reads arguments and calls the service |
| [TaskService.java](src/main/java/com/fructum/todo/TaskService.java) | Skips blanks, cleans titles and calls `output.write(title)` |
| [TaskOutput.java](src/main/java/com/fructum/todo/TaskOutput.java) | Defines the method every output must provide |
| [ConsoleTaskOutput.java](src/main/java/com/fructum/todo/ConsoleTaskOutput.java) | Implements that method by printing a line |

In Lesson 03, Maven supplied a library. Here, a dependency is an **object** that another object needs. Find the line in TaskService that makes the decision to print to the console.

```java
private final TaskOutput output = new ConsoleTaskOutput();
```

The field uses an interface, yet every service still creates the same implementation. What would happen if a test wanted to capture titles in memory?

## 3. Move the decision

**Inversion of control (IoC)** is the broader principle of moving control to an external component. Here we move the choice and creation of the output outside TaskService. **Dependency injection (DI)** is the technique we use to pass that object in. Passing it through the constructor is called **constructor injection**.

Here's the pattern with a different dependency.

```java
class ReminderService {
    private final java.time.Clock clock;

    public ReminderService(java.time.Clock clock) {
        this.clock = clock;
    }
}
```

A constructor has the class name and no return type. The caller supplies the parameter. In `this.clock = clock`, the left side is the field on this instance and the right side is the parameter. The `final` field can be assigned once. The object it references can still have mutable state.

## 4. Your assignment

1. In TaskService, keep the private final field and remove its initializer.
2. Write a public constructor that takes a `TaskOutput` and assigns it to the field. Leave `add` unchanged.
3. In TodoApp, create the console output and pass it to the service constructor. Once you declare a constructor with a parameter, Java stops providing the implicit no-argument constructor.
4. Repeat the build and run commands from step 1 while staying in the lesson directory. Then run the check below.

```bash
javac -cp target/classes -d target/checks checks/InjectionCheck.java
java -cp target/classes:target/checks com.fructum.todo.InjectionCheck
```

The [check](checks/InjectionCheck.java) lives outside Maven's test folder so the starter builds before the constructor exists. It intentionally fails to compile until you add the constructor. It gives two services separate recording outputs and expects `Constructor injection verified`.

## 5. How Spring fits in

Today, main creates the objects and connects them. In Spring, the application context can create and manage these objects as **beans**. With one matching output bean and one service constructor, Spring can supply the output when creating the service. The logic inside `add` stays the same.

**Review question** If both versions produce identical terminal output, what does the recording check prove that a terminal run cannot?
