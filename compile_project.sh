#!/bin/sh
set -eu

ANTLR_JAR="Frontend/antlr-3.5.3-complete.jar"
TEST_CLASS="build/test-classes"
APP_CLASS="build/classes"
APP_JAR="build/compilator/CompilatorWhile.jar"

mkdir -p "$APP_CLASS" "$TEST_CLASS" "$(dirname "$APP_JAR")"

javac -cp "$ANTLR_JAR" -d "$APP_CLASS" Frontend/*.java Backend/Runtime/*.java
jar cfe "$APP_JAR" Main -C "$APP_CLASS" .

find tests -name '*.java' -print0 | xargs -0 javac -cp "$APP_JAR:$ANTLR_JAR" -d "$TEST_CLASS"

java -cp "$TEST_CLASS:$APP_JAR:$ANTLR_JAR" TestRunner