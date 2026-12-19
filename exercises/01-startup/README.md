# Phase 01 — Understanding Java

In this lesson, you'll compile a Java program, inspect its bytecode, and use command-line arguments to print task titles.

## 1. Your development environment

Here's what we found during the initial setup.

| Component | Status |
|---|---|
| Operating system | Ubuntu |
| Java 17 | ✅ Installed |
| Java compiler (`javac`) | ✅ Installed |
| Java 21 | ❌ Not installed |
| Maven | ❌ Not installed |
| Spring Boot project | Pending |

We'll use Java 17 for this exercise and target Java 21 for our Spring Boot project. Network restrictions prevented us from downloading the Spring Boot setup dependencies during the initial check.

Track your progress in [LEARNING.md](../../LEARNING.md).

---

## 2. How Java actually works

In Go, you typically compile source code into a native executable. In Java, the compiler first produces a file containing bytecode.

```text
        TodoApp.java
        (Source code)
              │
              ▼
            javac
        (Java compiler)
              │
              ▼
        TodoApp.class
          (Bytecode)
              │
              ▼
             JVM
    (Java Virtual Machine)
              │
              ▼
         Machine code
              │
              ▼
             CPU
```

The Java Virtual Machine (JVM) executes bytecode. It can interpret instructions and use a Just-In-Time (JIT) compiler to translate frequently executed code into native machine code.

The same bytecode can run on different operating systems and processors with compatible JVMs. That's the idea behind *Write Once, Run Anywhere*.

### JDK vs JRE vs JVM

| Component | Full form | Responsibility |
|---|---|---|
| JVM | Java Virtual Machine | Executes bytecode |
| JRE | Java Runtime Environment | Provides the JVM and libraries required to run Java applications |
| JDK | Java Development Kit | Provides the runtime and development tools such as the compiler |

Here's how the components fit together conceptually.

```text
JDK
├── Development tools
│   ├── javac
│   ├── javap
│   ├── javadoc
│   └── jar
│
└── Runtime environment (JRE)
    ├── Standard libraries
    └── JVM
        ├── Class Loader
        ├── Garbage Collector
        ├── Interpreter
        └── JIT Compiler
```

Modern JDK distributions bundle the runtime, so you generally don't need to install a separate JRE.

---

## 3. Your first practical exercise

Here's the original starter code for [TodoApp.java](TodoApp.java). If you've already completed the exercise, keep your solution and use this snippet for comparison.

```java
public class TodoApp {
    public static void main(String[] args) {
        // Exercise 1: Print the first argument as the task title when present.
        System.out.println("No task provided");
    }
}
```

| Part | Meaning |
|---|---|
| `public` | Makes the class or method accessible from other classes |
| `class` | Declares a class |
| `static` | Lets Java call the method without creating a `TodoApp` object |
| `void` | Indicates that the method returns no value |
| `main` | Names the entry point of this application |
| `String[] args` | Holds the command-line arguments as an array of strings |
| `System.out.println()` | Prints a line to standard output |

Remember `static`. We'll revisit it when learning about Spring dependency injection.

### Step 1 — Compile the application

Open a terminal in the project root and run these commands.

```bash
cd exercises/01-startup
javac TodoApp.java
ls
```

Look for these two files alongside this README.

```text
TodoApp.java
TodoApp.class
```

### Step 2 — Execute the application

```bash
java TodoApp
```

Expected output

```text
No task provided
```

### Step 3 — Inspect the bytecode

```bash
javap -c TodoApp
```

The starter version of `main` contains these instructions. Your offsets and instructions may change as you add conditions and loops.

```text
0: getstatic
3: ldc
5: invokevirtual
8: return
```

The Java compiler generated these JVM instructions. You don't need to memorize them.

---

## 4. Your first assignment

Modify `TodoApp.java` to support the following behavior. Recompile with `javac TodoApp.java` after each edit.

### Case 1 — No arguments

```bash
java TodoApp
```

```text
No task provided
```

### Case 2 — With an argument

```bash
java TodoApp "Learn Spring Boot"
```

```text
Task: Learn Spring Boot
```

### Case 3 — Different argument

```bash
java TodoApp "Buy groceries"
```

```text
Task: Buy groceries
```

### Hints

- Check `args.length` before reading the array.
- Use `args[0]` to access the first argument.
- Use `if` and `else` to handle the two cases.
- Concatenate strings with `+`.

## 5. Quick interview questions

Try answering these in your own words.

1. Why is Java considered platform-independent?
2. What is the difference between the JDK and the JVM?
3. Why is the `main` method `static` in this program?
4. What happens if you modify `TodoApp.java` and execute `java TodoApp` without recompiling?

Don't worry about getting everything right. Try the last question in your terminal and compare the result with your prediction.
