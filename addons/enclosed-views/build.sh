#!/usr/bin/env bash
# Run from the completed Bato Minecraft Lab 3 build directory.
set -euo pipefail
source_dir=$(cd "$(dirname "$0")" && pwd)
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
cp="$(find -H shared -name '*.jar' | paste -sd:):$(find out -maxdepth 1 -name '*.jar' | paste -sd:):annotations.jar"
javac -proc:none --release 25 -cp "$cp" -d "$tmp/classes" "$source_dir"/src/*.java
javac -proc:none --release 25 -cp "$tmp/classes" -d "$tmp/tests" "$source_dir"/tests/ProbeTest.java
java -ea -cp "$tmp/classes:$tmp/tests" lab.walk.ProbeTest
cp "$source_dir"/resources/*.json "$tmp/classes/"
jar cf "$tmp/cave-preview.jar" -C "$tmp/classes" .
cp "$tmp/cave-preview.jar" out/
