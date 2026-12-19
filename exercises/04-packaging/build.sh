#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

app=../03-dependencies
library="$HOME/.m2/repository/org/apache/commons/commons-lang3/3.1/commons-lang3-3.1.jar"
mvn -o -f "$app/pom.xml" package

mkdir -p target
cp "$app/target/todo-cli-1.0.0-SNAPSHOT.jar" target/thin.jar
cp "$library" target/commons-lang3-3.1.jar

# Merge this one library while preserving the application's manifest.
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
(cd "$stage" && jar xf "$library")
rm "$stage/META-INF/MANIFEST.MF"
cp target/thin.jar target/fat.jar
jar --update --file target/fat.jar -C "$stage" .
ls -lh target/*.jar
