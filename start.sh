#!/bin/bash
set -e
echo "======================================================================="
echo "Building Software Development Document Environment..."
echo "======================================================================="
mvn clean package -DskipTests

echo "======================================================================="
echo "Starting Application..."
echo "======================================================================="
java -jar target/sdm-1.0.0.jar
