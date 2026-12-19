# Lesson 07 — Choose an output and follow a bean's lifetime

From the repository root, try the same title with three destinations.

```bash
cd exercises/07-spring-core
bash run.sh console "  Learn   Spring  "
bash run.sh file "  Learn   Spring  "
bash run.sh unknown "Learn Spring"
```

## Choose one output at runtime

Lesson 06 used a loop to call every output in a list. Here [AppConfig](src/main/java/com/fructum/todo/AppConfig.java) registers two beans named after their factory methods, `console` and `file`. Each lambda implements the single method of TaskOutput. Both print to the terminal. The file implementation simulates a write.

Spring supplies [TaskService](src/main/java/com/fructum/todo/TaskService.java) with a `Map<String, TaskOutput>`. Keys are bean names and values are instances. The first CLI argument supplies the key. Calling `outputs.get(destination)` selects the output for that call. An unknown key returns null, so the service checks it before calling write.

## Read the console trace

| Line | What happened |
|---|---|
| `Ready: [console, file]` | Spring called `@PostConstruct` after injecting the map. |
| `Same service: true` | Two lookups returned the same singleton for this bean definition in this context. |
| `Same draft: false` | [TaskDraft](src/main/java/com/fructum/todo/TaskDraft.java) has prototype scope. Each lookup creates a fresh instance. |
| `Task: Learn Spring` | Only the selected output handled the cleaned title. |
| `TaskService closed` | Try-with-resources closed the context and Spring called `@PreDestroy` on the singleton. |

Spring leaves prototype cleanup to the caller. Injecting a prototype directly into a singleton constructor resolves it once. Request a new instance for each use with an ObjectProvider when needed.

**Quick experiment** Predict which line changes if you remove `@Scope` from TaskDraft. Then restore the annotation. Continue to the [Spring Boot backend](../../README.md).
