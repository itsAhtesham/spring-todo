# Lesson 04 — Thin JAR vs fat JAR

Can the same JAR work with no arguments and fail with one? Use [your TodoApp](../03-dependencies/src/main/java/com/fructum/todo/TodoApp.java) to find out.

## 1. Build two archives from the same code

From the repository root, run these commands.

```bash
cd exercises/04-packaging
bash build.sh
```

[The script](build.sh) runs Maven offline against Lesson 03, copies the ordinary JAR into this lesson's target directory, and adds the unpacked Commons Lang classes and resources to a second copy. It keeps the application's manifest. Both archives still require Java.

This manual merge is a teaching example for this one library. With many libraries, duplicate resources, service descriptors and signatures need special handling.

## 2. Predict the first failing line

```bash
java -jar target/thin.jar
java -jar target/thin.jar "Learn Maven"
```

The first command prints `No task provided`. The second throws `NoClassDefFoundError` for `StringUtils`. On this JVM the early return completes before the first call to Commons Lang. With a title, the loop reaches `StringUtils.isBlank(arg)`.

Maven supplied Commons Lang to the compiler. Launching Java separately does not make Maven's cache part of the runtime classpath. The manifest identifies your main class but contains no classpath entry for Commons Lang.

## 3. Supply the dependency two ways

```bash
java -cp "target/thin.jar:target/commons-lang3-3.1.jar" com.fructum.todo.TodoApp "  Learn   Maven  "
java -jar target/fat.jar "  Learn   Maven  "
```

Both should print `Task: Learn Maven`. The colon separates classpath entries on Linux. With `-jar`, Java ignores a separate `-cp` option, so the first command names the main class explicitly.

## 4. Inspect the evidence

```bash
jar tf target/thin.jar | grep -E '/(TodoApp|StringUtils).class$'
jar tf target/fat.jar | grep -E '/(TodoApp|StringUtils).class$'
```

The thin JAR contains only TodoApp among these two classes. The merged JAR contains both. To see where Java actually loads StringUtils, run the following commands.

```bash
java -Xlog:class+load=info -cp "target/thin.jar:target/commons-lang3-3.1.jar" com.fructum.todo.TodoApp "Test" | grep 'lang3.StringUtils source'
java -Xlog:class+load=info -jar target/fat.jar "Test" | grep 'lang3.StringUtils source'
```

## 5. How Spring Boot packages dependencies

A typical executable Spring Boot JAR keeps application classes in `BOOT-INF/classes/` and whole dependency JARs in `BOOT-INF/lib/`. The manifest's `Main-Class` starts Boot's launcher. The launcher loads the nested libraries and invokes your application's `Start-Class`.

See the Spring Boot guides to [nested JARs](https://docs.spring.io/spring-boot/specification/executable-jar/nested-jars.html) and [launching executable archives](https://docs.spring.io/spring-boot/specification/executable-jar/launching.html).

## Your experiment

Predict what happens with `java -jar target/thin.jar "   "`, then run it. How many arguments does Java receive? Which method must run before the loop can skip a blank title? Compare the result with `java -jar target/fat.jar "   "`.
