#!/usr/bin/env sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
mkdir -p "$ROOT/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/out" "$ROOT"/src/*.java
java -Djava.awt.headless=true -cp "$ROOT/out" SmokeTest
java -Djava.awt.headless=true -cp "$ROOT/out" MotorSimulacaoTest
java -Djava.awt.headless=true -cp "$ROOT/out" SemaforoTest
java -Djava.awt.headless=true -cp "$ROOT/out" SemaforoInterfaceTest
