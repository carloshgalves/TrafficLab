#!/usr/bin/env python3
"""Exporta o projeto-base do aluno sem histórico ou solução docente.

Uso (somente pelo responsável):
    python3 scripts/exportar_aluno.py --destino dist/trafficlab-aluno

Não cria repositórios, commits nem publicações. Falha antes de produzir o pacote
se um esqueleto, arquivo autorizado ou teste de compilação estiver inválido.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

RAIZ = Path(__file__).resolve().parents[1]

# Lista POSITIVA: toda alteração nesta lista exige revisão humana.
INFRAESTRUTURA = (
    "ConfiguracaoTrafficLab.java",
    "Direcao.java",
    "MotorSimulacao.java",
    "PainelTransito.java",
    "CenarioVeiculos.java",
    "TesteSemaforo.java",
)
EXERCICIOS = (
    "EstadoSemaforo.java",
    "Semaforo.java",
    "FaseCruzamento.java",
    "ControladorTrafego.java",
    "Veiculo.java",
    "Main.java",
    "StarterSmokeTest.java",
)
ARQUIVOS_BASE = ("README.md", "executar.sh", "executar.bat", "testar.sh")
TODOS = tuple(sorted(
    [f"src/{nome}" for nome in INFRAESTRUTURA + EXERCICIOS]
    + list(ARQUIVOS_BASE)
))

# Marcadores claros de que as tarefas-alvo NÃO estão solucionadas.
TAREFAS_OBRIGATORIAS = {
    "Semaforo.java": ("TODO AULA 3", "return null;"),
    "ControladorTrafego.java": ("TODO AULA 4", "private void avancarFase()", "private void aplicarFase()"),
    "Veiculo.java": ("TODO AULA 5", "TODO AULA 6"),
}

# Controles negativos simples contra colagem acidental de respostas.
# Não dispensam revisão humana de cada arquivo autorizado.
FRAGMENTOS_RESOLVIDOS = {
    "Semaforo.java": ("return estado;", "estado = estadoInicial;", "estado = novoEstado;"),
    "ControladorTrafego.java": (
        "fase = FaseCruzamento.NORTE_SUL_AMARELO;",
        "fase = FaseCruzamento.LESTE_OESTE_VERDE;",
    ),
    "Veiculo.java": ("posicao += velocidade;", "emMovimento = false;", "controlador.fluxoLiberado(direcao)"),
}
TRECHOS_PRIVADOS = (
    "github.com/carloshgalves/TrafficLab",
    "docs/SOURCE_OF_TRUTH.md",
    "docs/DECISIONS/",
    "Solução de Referência",
    "gabarito docente",
)


def copiar_texto(origem: Path, destino: Path) -> None:
    if origem.is_symlink() or not origem.is_file():
        raise ValueError(f"Arquivo ausente, não regular ou link simbólico: {origem}")
    texto = origem.read_text(encoding="utf-8")
    if "\x00" in texto:
        raise ValueError(f"Conteúdo binário inesperado: {origem}")
    destino.parent.mkdir(parents=True, exist_ok=True)
    destino.write_text(texto, encoding="utf-8", newline="\n")


def revisar_esqueletos(pacote: Path) -> None:
    for nome, marcadores in TAREFAS_OBRIGATORIAS.items():
        texto = (pacote / "src" / nome).read_text(encoding="utf-8")
        for marcador in marcadores:
            if marcador not in texto:
                raise ValueError(f"Esqueleto alterado sem revisão: {nome} (falta {marcador})")
        for fragmento in FRAGMENTOS_RESOLVIDOS[nome]:
            if fragmento in texto:
                raise ValueError(f"Possível resposta no esqueleto {nome}: {fragmento}")

    encontrados = set()
    for p in pacote.rglob("*"):
        if p.is_symlink():
            raise ValueError("O pacote não pode conter links simbólicos.")
        if p.is_file():
            caminho = p.relative_to(pacote).as_posix()
            encontrados.add(caminho)
            texto = p.read_text(encoding="utf-8")
            for proibido in TRECHOS_PRIVADOS:
                if proibido.casefold() in texto.casefold():
                    raise ValueError(f"Referência interna no pacote: {caminho}")
            if p.name.startswith(".") or "/." in caminho:
                raise ValueError(f"Arquivo oculto proibido: {caminho}")
    if encontrados != set(TODOS):
        raise ValueError(f"Conteúdo inesperado ou ausente: {sorted(encontrados ^ set(TODOS))}")

    for nome in ("Semaforo.java", "ControladorTrafego.java", "Veiculo.java"):
        fonte = (pacote / "src" / nome).read_bytes()
        if fonte == (RAIZ / "src" / nome).read_bytes():
            raise ValueError(f"Resposta privada copiada integralmente: {nome}")


def verificar_compilacao(pacote: Path) -> None:
    fontes = sorted((pacote / "src").glob("*.java"))
    try:
        with tempfile.TemporaryDirectory(prefix="trafficlab-build-") as pasta:
            compilacao = subprocess.run(
                ["javac", "--release", "17", "-encoding", "UTF-8",
                 "-Xlint:all", "-d", pasta, *map(str, fontes)],
                capture_output=True, text=True, timeout=60, check=False
            )
            if compilacao.returncode or compilacao.stderr.strip():
                raise RuntimeError("Compilação falhou/gerou avisos:\n" + compilacao.stdout
                                   + compilacao.stderr)
            teste = subprocess.run(
                ["java", "-Djava.awt.headless=true", "-cp", pasta, "StarterSmokeTest"],
                capture_output=True, text=True, timeout=30, check=False
            )
            if teste.returncode or "OK:" not in teste.stdout:
                raise RuntimeError("Smoke test falhou:\n" + teste.stdout + teste.stderr)
    except FileNotFoundError as erro:
        raise RuntimeError("JDK ausente: javac e java são necessários para exportar.") from erro


def exportar(projeto: Path, destino: Path) -> Path:
    projeto = projeto.resolve()
    destino = destino.resolve()
    if destino.exists():
        raise ValueError(f"Destino já existe; escolha pasta nova: {destino}")
    destino.parent.mkdir(parents=True, exist_ok=True)

    temporario = Path(tempfile.mkdtemp(prefix=".trafficlab-aluno-", dir=destino.parent))
    try:
        for nome in INFRAESTRUTURA:
            copiar_texto(projeto / "src" / nome, temporario / "src" / nome)
        for nome in EXERCICIOS:
            copiar_texto(projeto / "templates" / "aluno" / "src" / nome,
                         temporario / "src" / nome)
        for nome in ARQUIVOS_BASE:
            copiar_texto(projeto / "templates" / "aluno" / nome,
                         temporario / nome)
        revisar_esqueletos(temporario)
        verificar_compilacao(temporario)

        manifesto = {
            "formato": "trafficlab-starter-v1",
            "arquivos": [
                {"caminho": nome,
                 "sha256": hashlib.sha256((temporario / nome).read_bytes()).hexdigest()}
                for nome in TODOS
            ],
        }
        (temporario / "manifesto-exportacao.json").write_text(
            json.dumps(manifesto, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8"
        )
        for nome in ("executar.sh", "testar.sh"):
            (temporario / nome).chmod(0o755)
        os.replace(temporario, destino)
        return destino
    finally:
        if temporario.exists():
            shutil.rmtree(temporario)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--destino", required=True, type=Path,
                        help="Pasta NOVA para gerar e validar o pacote do aluno")
    args = parser.parse_args()
    try:
        destino = exportar(RAIZ, args.destino)
    except (ValueError, OSError, RuntimeError) as erro:
        parser.exit(1, f"Exportação BLOQUEADA: {erro}\n")
    print(f"Pacote gerado e testado localmente: {destino}")
    print("NÃO foi criado nem publicado nenhum repositório público.")
    print("Confira o manifesto e faça revisão humana antes de distribuir.")


if __name__ == "__main__":
    main()
