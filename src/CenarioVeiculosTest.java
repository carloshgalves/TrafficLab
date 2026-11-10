import java.util.List;

/** Testes da infraestrutura fornecida: gerar, mover, remover e reiniciar. */
public final class CenarioVeiculosTest {
    private static int verificacoes;

    private CenarioVeiculosTest() {
    }

    public static void main(String[] args) {
        testarGeracaoDeterministica();
        testarLimitesERemocao();
        testarFilaAoParar();
        testarReinicio();
        System.out.println("OK: " + verificacoes + " verificações de cenário passaram.");
    }

    private static void testarGeracaoDeterministica() {
        CenarioVeiculos cenario = new CenarioVeiculos();
        verificar(cenario.getVeiculos().isEmpty(), "inicia sem veículos");
        cenario.atualizar();
        verificar(cenario.getVeiculos().size() == 2, "primeiro passo gera par norte-sul");
        verificar(cenario.getVeiculos().get(0).getDirecao() == Direcao.NORTE, "primeiro norte");
        verificar(cenario.getVeiculos().get(1).getDirecao() == Direcao.SUL, "segundo sul");
        verificar(cenario.getVeiculos().get(0).getPosicao() == 22, "primeiro passo já move");
        avancar(cenario, 23);
        verificar(cenario.getVeiculos().size() == 2, "nenhum spawn extra até o passo 24");
        cenario.atualizar();
        verificar(cenario.getVeiculos().size() == 4, "passo 25 gera par leste-oeste");
        verificar(cenario.getVeiculos().get(2).getDirecao() == Direcao.LESTE, "terceiro leste");
        verificar(cenario.getVeiculos().get(3).getDirecao() == Direcao.OESTE, "quarto oeste");
        avancar(cenario, 24);
        verificar(cenario.getVeiculos().size() == 6, "passo 49 gera outro par NS");
        verificar(cenario.getVeiculos().get(4).getDirecao() == Direcao.NORTE, "novo norte");
        verificar(cenario.getVeiculos().get(0) != cenario.getVeiculos().get(4), "instâncias distintas");
        try {
            cenario.getVeiculos().clear();
            throw new AssertionError("a interface não pode remover objetos da lista");
        } catch (UnsupportedOperationException esperado) {
            verificacoes++;
        }
    }

    private static void testarLimitesERemocao() {
        CenarioVeiculos cenario = new CenarioVeiculos();
        boolean encontrouRemocao = false;
        int anterior = 0;
        for (int passo = 1; passo <= 1500; passo++) {
            cenario.atualizar();
            List<Veiculo> veiculos = cenario.getVeiculos();
            verificar(veiculos.size() <= 24, "não ultrapassa limite de veículos");
            if (veiculos.size() < anterior) {
                encontrouRemocao = true;
            }
            anterior = veiculos.size();
            for (int i = 0; i < veiculos.size(); i++) {
                Veiculo a = veiculos.get(i);
                verificar(a.getPosicao() <= ConfiguracaoTrafficLab.MAPA_TAMANHO + 20,
                        "veículo que saiu do mapa é removido");
                for (int j = i + 1; j < veiculos.size(); j++) {
                    Veiculo b = veiculos.get(j);
                    if (a.getDirecao() == b.getDirecao()) {
                        verificar(Math.abs(a.getPosicao() - b.getPosicao()) >= 40,
                                "sem sobreposição na mesma faixa");
                    }
                    verificar(!sobrepostos(a, b), "veículos não devem se sobrepor no mapa");
                }
            }
        }
        verificar(encontrouRemocao, "veículos são removidos após atravessar o mapa");
    }

    private static boolean sobrepostos(Veiculo a, Veiculo b) {
        int[] primeiro = retangulo(a);
        int[] segundo = retangulo(b);
        return primeiro[0] < segundo[2] && segundo[0] < primeiro[2]
                && primeiro[1] < segundo[3] && segundo[1] < primeiro[3];
    }

    private static int[] retangulo(Veiculo v) {
        int centroX = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int centroY = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int d = ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int p = v.getPosicao();
        if (v.getDirecao() == Direcao.NORTE) {
            return new int[] {centroX - d - 9, ConfiguracaoTrafficLab.MAPA_Y + p - 14,
                    centroX - d + 9, ConfiguracaoTrafficLab.MAPA_Y + p + 14};
        }
        if (v.getDirecao() == Direcao.SUL) {
            int y = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO - p;
            return new int[] {centroX + d - 9, y - 14, centroX + d + 9, y + 14};
        }
        if (v.getDirecao() == Direcao.LESTE) {
            int x = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO - p;
            return new int[] {x - 14, centroY - d - 9, x + 14, centroY - d + 9};
        }
        int x = ConfiguracaoTrafficLab.MAPA_X + p;
        return new int[] {x - 14, centroY + d - 9, x + 14, centroY + d + 9};
    }

    private static void testarFilaAoParar() {
        CenarioVeiculos cenario = new CenarioVeiculos();
        avancar(cenario, 49);
        Veiculo primeiro = cenario.getVeiculos().get(0);
        Veiculo segundo = cenario.getVeiculos().get(4);
        verificar(primeiro.getDirecao() == Direcao.NORTE, "primeiro veículo da fila ao norte");
        verificar(segundo.getDirecao() == Direcao.NORTE, "segundo veículo da fila ao norte");
        primeiro.parar();
        int parado = primeiro.getPosicao();
        for (int i = 0; i < 75; i++) {
            cenario.atualizar();
            verificar(primeiro.getPosicao() == parado, "veículo manualmente parado fica imóvel");
            verificar(primeiro.getPosicao() - segundo.getPosicao() >= 40,
                    "seguidor mantém distância do veículo parado");
        }
        int antes = segundo.getPosicao();
        primeiro.retomar();
        avancar(cenario, 10);
        verificar(segundo.getPosicao() > antes, "fila retoma quando o veículo da frente anda");
    }

    private static void testarReinicio() {
        CenarioVeiculos cenario = new CenarioVeiculos();
        avancar(cenario, 90);
        verificar(!cenario.getVeiculos().isEmpty(), "há veículos antes de reiniciar");
        cenario.reiniciar();
        verificar(cenario.getVeiculos().isEmpty(), "reinício limpa todos os veículos");
        cenario.atualizar();
        verificar(cenario.getVeiculos().size() == 2, "geração começa de novo no primeiro passo");
        verificar(cenario.getVeiculos().get(0).getDirecao() == Direcao.NORTE,
                "reinício restaura a sequência de geração");
    }

    private static void avancar(CenarioVeiculos cenario, int n) {
        for (int i = 0; i < n; i++) {
            cenario.atualizar();
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        verificacoes++;
    }
}
