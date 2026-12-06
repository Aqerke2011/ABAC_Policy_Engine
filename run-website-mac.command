#!/bin/bash
cd "$(dirname "$0")"
mvn -q package -DskipTests
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar --web
