"""Testes do exportador: pacote incompleto, isolamento e falha fechada.

Executar no repositório privado:
    python3 -m unittest discover -s scripts -p 'test_exportar_aluno.py' -v
"""
import json
from pathlib import Path
import shutil
import tempfile
import unittest

from exportar_aluno import RAIZ, EXERCICIOS, INFRAESTRUTURA, exportar


class ExportacaoAlunoTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(prefix="trafficlab-export-test-")
        self.addCleanup(self.tmp.cleanup)
        self.base = Path(self.tmp.name)
        self.projeto = self.base / "projeto"
        (self.projeto / "src").mkdir(parents=True)
        (self.projeto / "templates").mkdir()
        for nome in INFRAESTRUTURA:
            shutil.copyfile(RAIZ / "src" / nome, self.projeto / "src" / nome)
        shutil.copytree(RAIZ / "templates" / "aluno",
                        self.projeto / "templates" / "aluno")

    def test_pacote_compila_e_so_tem_arquivos_permitidos(self):
        destino = exportar(self.projeto, self.base / "saida")
        manifesto = json.loads((destino / "manifesto-exportacao.json").read_text(encoding="utf-8"))
        arquivos = {item["caminho"] for item in manifesto["arquivos"]}
        self.assertEqual(manifesto["formato"], "trafficlab-starter-v1")
        self.assertEqual(len(arquivos), len(INFRAESTRUTURA) + len(EXERCICIOS) + 4)
        self.assertFalse((destino / ".git").exists())
        self.assertFalse((destino / "src" / "ControladorTrafegoTest.java").exists())
        self.assertIn("TODO AULA 6", (destino / "src" / "Veiculo.java").read_text(encoding="utf-8"))

    def test_exportacao_repetivel_e_arquivo_privado_nao_entra(self):
        (self.projeto / "src" / "GabaritoSecreto.java").write_text(
            "public class GabaritoSecreto { String senha = \"segredo\"; }", encoding="utf-8")
        a = exportar(self.projeto, self.base / "saidaA")
        b = exportar(self.projeto, self.base / "saidaB")
        self.assertEqual((a / "manifesto-exportacao.json").read_bytes(),
                         (b / "manifesto-exportacao.json").read_bytes())
        self.assertFalse((a / "src" / "GabaritoSecreto.java").exists())

    def test_bloqueia_esqueleto_com_resposta_completa(self):
        origem = RAIZ / "src" / "Semaforo.java"
        shutil.copyfile(origem, self.projeto / "templates" / "aluno" / "src" / "Semaforo.java")
        with self.assertRaisesRegex(ValueError, "Esqueleto alterado"):
            exportar(self.projeto, self.base / "saida")

    def test_bloqueia_resposta_inserida_ao_lado_de_todo(self):
        caminho = self.projeto / "templates" / "aluno" / "src" / "Semaforo.java"
        texto = caminho.read_text(encoding="utf-8")
        caminho.write_text(texto.replace("// null deixa", "// return estado;\n        // null deixa"), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "Possível resposta"):
            exportar(self.projeto, self.base / "saida")

    def test_bloqueia_referencia_privada_em_documentacao(self):
        caminho = self.projeto / "templates" / "aluno" / "README.md"
        with caminho.open("a", encoding="utf-8") as arquivo:
            arquivo.write("\nhttps://github.com/carloshgalves/TrafficLab\n")
        with self.assertRaisesRegex(ValueError, "Referência interna"):
            exportar(self.projeto, self.base / "saida")

    def test_bloqueia_link_simbolico_de_infraestrutura(self):
        caminho = self.projeto / "src" / "Direcao.java"
        caminho.unlink()
        caminho.symlink_to(RAIZ / "src" / "Direcao.java")
        with self.assertRaisesRegex(ValueError, "link simbólico"):
            exportar(self.projeto, self.base / "saida")

    def test_nao_sobrescreve_destino_existente(self):
        destino = self.base / "saida"
        destino.mkdir()
        (destino / "importante.txt").write_text("preservar", encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "já existe"):
            exportar(self.projeto, destino)
        self.assertEqual((destino / "importante.txt").read_text(encoding="utf-8"), "preservar")


if __name__ == "__main__":
    unittest.main()
