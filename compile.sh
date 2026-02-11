#!/bin/bash
set -e
mkdir -p bin
javac -d bin -cp "lib/*" src/com/university/payroll/model/*.java src/com/university/payroll/dao/*.java src/com/university/payroll/ui/*.java
echo "Compilation complete."
