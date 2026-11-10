#!/usr/bin/env sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
mkdir -p "$ROOT/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/out" "$ROOT"/src/*.java
for TEST in SmokeTest MotorSimulacaoTest SemaforoTest SemaforoInterfaceTest ControladorTrafegoTest ControladorInterfaceTest VeiculoTest CenarioVeiculosTest VeiculoInterfaceTest ObedienciaSemaforoTest SegurancaCruzamentoTest ObedienciaInterfaceTest SuavizacaoVisualTest; do
    java -Djava.awt.headless=true -cp "$ROOT/out" "$TEST"
done
