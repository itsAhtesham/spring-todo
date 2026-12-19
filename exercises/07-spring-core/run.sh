#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn -q clean compile org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath \
    -Dmdep.outputFile=target/classpath.txt
exec java -cp "target/classes:$(cat target/classpath.txt)" com.fructum.todo.TodoApp "$@"
