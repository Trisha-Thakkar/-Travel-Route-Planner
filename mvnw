#!/bin/sh
# Maven Wrapper script
# Based on https://github.com/takari/maven-wrapper

MVNW_REPOURL=""
MVNW_VERBOSE="${MVNW_VERBOSE:-false}"

BASEDIR=$(cd "$(dirname "$0")" && pwd)

MAVEN_PROJECTBASEDIR="$BASEDIR"

WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVA_CMD="$JAVA_HOME/bin/java"
else
  JAVA_CMD="java"
fi

exec "$JAVA_CMD" -classpath "$WRAPPER_JAR" -Dmaven.multiModuleProjectDirectory="$MAVEN_PROJECTBASEDIR" org.apache.maven.wrapper.MavenWrapperMain "$@"
