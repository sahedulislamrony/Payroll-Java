#!/bin/bash

# Create lib directory if it doesn't exist
mkdir -p lib

# Download MongoDB driver dependencies
echo "Downloading MongoDB driver dependencies..."

curl -L -o lib/bson-4.10.2.jar https://repo1.maven.org/maven2/org/mongodb/bson/4.10.2/bson-4.10.2.jar
curl -L -o lib/mongodb-driver-core-4.10.2.jar https://repo1.maven.org/maven2/org/mongodb/mongodb-driver-core/4.10.2/mongodb-driver-core-4.10.2.jar
curl -L -o lib/mongodb-driver-sync-4.10.2.jar https://repo1.maven.org/maven2/org/mongodb/mongodb-driver-sync/4.10.2/mongodb-driver-sync-4.10.2.jar
curl -L -o lib/openpdf-1.3.30.jar https://repo1.maven.org/maven2/com/github/librepdf/openpdf/1.3.30/openpdf-1.3.30.jar

echo "Dependencies downloaded to lib/"
