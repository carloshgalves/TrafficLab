import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Testes de cenário prolongado para evitar entrada proibida e colisões. */
public final class SegurancaCruzamentoTest {
    private static int verificacoes;
    private static final int LIMITE = ConfiguracaoTrafficLab.LIMITE_PARADA;
    private static final int SAIDA_INTERSECAO = ConfiguracaoTrafficLab.MAPA_TAMANHO / 2
            + ConfiguracaoTrafficLab.LARGURA_VIA / 2 + 14;

    private SegurancaCruzamentoTest() {}

    public static void main(String[] args) {
        testarConfiguracaoDeVelocidade();
        testarCenarioLongo();
        testarReinicioDeterministico();
        testarUsoInvalido();
        System.out.println("OK: " + verificacoes + " verificações de segurança no cruzamento.");
    }

    /** Compara o ritmo de observação da Aula 6 sem mudar as Aulas 4 e 5. */
    private static void testarConfiguracaoDeVelocidade() {
        ControladorTrafego aula4 = new ControladorTrafego();
        ControladorTrafego aula6 = new ControladorTrafego(true);
        CenarioVeiculos carros5 = new CenarioVeiculos();
        CenarioVeiculos carros6 = new CenarioVeiculos(true);
        aula6.atualizar();
        carros6.atualizar(aula6);
        carros5.atualizar();
        verificar(carros6.getVeiculos().size() == 2, "Aula 6 gera dois carros no primeiro passo");
        verificar(carros6.getVeiculos().get(0).getVelocidade() == 10,
                "velocidade da Aula 6 reduzida a 10 por passo");
        verificar(carros5.getVeiculos().get(0).getVelocidade() == 6,
                "velocidade da Aula 5 não mudou");
        for (int i = 2; i <= 12; i++) {
            aula6.atualizar();
            carros6.atualizar(aula6);
        }
        verificar(carros6.getVeiculos().size() == 2, "Aula 6 ainda não gera LO no passo 12");
        aula6.atualizar();
        carros6.atualizar(aula6);
        verificar(carros6.getVeiculos().size() == 4, "Aula 6 gera LO no passo 13");
        verificar(aula6.getFase() == FaseCruzamento.NORTE_SUL_VERDE,
                "Aula 6 mantém verde NS por 24 passos");
        for (int i = 14; i <= 24; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.NORTE_SUL_AMARELO,
                "Aula 6 muda para amarelo no passo 24");
        for (int i = 25; i <= 36; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.TODOS_VERMELHOS_1,
                "Aula 6 libera intervalo vermelho no passo 36");
        for (int i = 37; i <= 42; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.LESTE_OESTE_VERDE,
                "Aula 6 abre LO no passo 42");
        for (int i = 43; i <= 66; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.LESTE_OESTE_AMARELO,
                "Aula 6 muda LO para amarelo no passo 66");
        for (int i = 67; i <= 78; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.TODOS_VERMELHOS_2,
                "Aula 6 entra no último intervalo vermelho no passo 78");
        for (int i = 79; i <= 84; i++) aula6.atualizar();
        verificar(aula6.getFase() == FaseCruzamento.NORTE_SUL_VERDE,
                "Aula 6 completa ciclo em 84 passos");
        for (int i = 1; i <= 8; i++) aula4.atualizar();
        verificar(aula4.getFase() == FaseCruzamento.NORTE_SUL_AMARELO,
                "Aula 4 continua com 8 passos por verde");
    }

    private static void testarCenarioLongo() {
        ControladorTrafego controlador = new ControladorTrafego(true);
        CenarioVeiculos cenario = new CenarioVeiculos(true);
        Map<Veiculo, Integer> posicoes = new IdentityHashMap<>();
        int passagensNS = 0;
        int passagensLO = 0;
        int esperas = 0;
        int maiorQuantidade = 0;
        boolean houveTravessiaDuranteVermelhoDepoisDeEntrar = false;
        for (int passo = 1; passo <= 42000; passo++) { // 500 ciclos completos
            posicoes.clear();
            for (Veiculo v : cenario.getVeiculos()) posicoes.put(v, v.getPosicao());
            controlador.atualizar();
            cenario.atualizar(controlador);
            List<Veiculo> carros = cenario.getVeiculos();
            verificar(carros.size() <= 24, "limite de objetos");
            maiorQuantidade = Math.max(maiorQuantidade, carros.size());
            for (int i = 0; i < carros.size(); i++) {
                Veiculo a = carros.get(i);
                int atual = a.getPosicao();
                int anterior = posicoes.containsKey(a) ? posicoes.get(a) : 14;
                boolean fluxoAberto = controlador.fluxoLiberado(a.getDirecao());
                verificar(!(anterior <= LIMITE && atual > LIMITE && !fluxoAberto),
                        "entrada proibida no passo " + passo + ": " + a.getDirecao());
                if (anterior <= LIMITE && atual > LIMITE) {
                    if (a.getDirecao() == Direcao.NORTE || a.getDirecao() == Direcao.SUL) passagensNS++;
                    else passagensLO++;
                }
                if (!fluxoAberto && atual <= LIMITE && anterior == atual && atual >= LIMITE - 28) esperas++;
                if (!fluxoAberto && anterior > LIMITE && atual > anterior) {
                    houveTravessiaDuranteVermelhoDepoisDeEntrar = true;
                }
                // Quando a fase oposta está verde, o carro não pode ocupar a interseção.
                if (a.getDirecao() == Direcao.NORTE || a.getDirecao() == Direcao.SUL) {
                    if (controlador.fluxoLiberado(Direcao.LESTE)) {
                        verificar(atual <= LIMITE || atual > SAIDA_INTERSECAO,
                                "NS ainda na interseção com LO verde");
                    }
                } else if (controlador.fluxoLiberado(Direcao.NORTE)) {
                    verificar(atual <= LIMITE || atual > SAIDA_INTERSECAO,
                            "LO ainda na interseção com NS verde");
                }
                for (int j = i + 1; j < carros.size(); j++) {
                    Veiculo b = carros.get(j);
                    if (a.getDirecao() == b.getDirecao()) {
                        verificar(Math.abs(a.getPosicao() - b.getPosicao()) >= 40,
                                "veículos na mesma faixa mantêm distância");
                    }
                    verificar(!sobrepostos(a, b), "não há colisão de retângulos no passo " + passo);
                }
            }
        }
        verificar(passagensNS > 100, "fluxo NS não fica faminto");
        verificar(passagensLO > 100, "fluxo LO não fica faminto");
        verificar(esperas > 100, "há filas e carros esperando no vermelho");
        verificar(maiorQuantidade > 4, "cenário inclui filas e múltiplos carros");
        verificar(houveTravessiaDuranteVermelhoDepoisDeEntrar,
                "carros dentro do cruzamento concluem travessia mesmo após fechamento");
        System.out.println("Cenário 500 ciclos: NS=" + passagensNS + ", LO=" + passagensLO
                + ", esperas=" + esperas + ", pico=" + maiorQuantidade);
    }

    private static void testarReinicioDeterministico() {
        ControladorTrafego controlador = new ControladorTrafego(true);
        CenarioVeiculos cenario = new CenarioVeiculos(true);
        List<String> estados1 = capturarSequencia(controlador, cenario, 220);
        controlador.reiniciar();
        cenario.reiniciar();
        verificar(cenario.getVeiculos().isEmpty(), "reinicia sem carros");
        verificar(controlador.getFase() == FaseCruzamento.NORTE_SUL_VERDE,
                "reinicia na fase inicial");
        List<String> estados2 = capturarSequencia(controlador, cenario, 220);
        verificar(estados1.equals(estados2), "reiniciar produz mesmo roteiro determinístico");
    }

    private static List<String> capturarSequencia(ControladorTrafego controlador,
            CenarioVeiculos cenario, int passos) {
        List<String> estados = new ArrayList<>();
        for (int i = 0; i < passos; i++) {
            controlador.atualizar();
            cenario.atualizar(controlador);
            StringBuilder assinatura = new StringBuilder(controlador.getFase().name());
            for (Veiculo v : cenario.getVeiculos()) {
                assinatura.append('|').append(v.getDirecao()).append(':').append(v.getPosicao());
            }
            estados.add(assinatura.toString());
        }
        return estados;
    }

    private static void testarUsoInvalido() {
        CenarioVeiculos cenario5 = new CenarioVeiculos();
        CenarioVeiculos cenario6 = new CenarioVeiculos(true);
        try {
            cenario6.atualizar();
            throw new AssertionError("atualizar sem controlador no CP6 não deveria funcionar");
        } catch (IllegalStateException esperado) { verificacoes++; }
        try {
            cenario6.atualizar(null);
            throw new AssertionError("controlador nulo no CP6 não deveria funcionar");
        } catch (IllegalArgumentException esperado) { verificacoes++; }
        try {
            cenario5.atualizar(new ControladorTrafego());
            throw new AssertionError("modo CP5 não deve ser CP6");
        } catch (IllegalArgumentException esperado) { verificacoes++; }
        verificar(cenario6.getVeiculos().isEmpty(), "falha de uso não inicia geração");
    }

    private static boolean sobrepostos(Veiculo a, Veiculo b) {
        int[] ra = retangulo(a);
        int[] rb = retangulo(b);
        return ra[0] < rb[2] && rb[0] < ra[2] && ra[1] < rb[3] && rb[1] < ra[3];
    }

    private static int[] retangulo(Veiculo veiculo) {
        int cx = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int cy = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int lado = ConfiguracaoTrafficLab.MAPA_TAMANHO;
        int d = ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int p = veiculo.getPosicao();
        if (veiculo.getDirecao() == Direcao.NORTE) {
            return new int[] {cx - d - 9, ConfiguracaoTrafficLab.MAPA_Y + p - 14,
                    cx - d + 9, ConfiguracaoTrafficLab.MAPA_Y + p + 14};
        }
        if (veiculo.getDirecao() == Direcao.SUL) {
            int y = ConfiguracaoTrafficLab.MAPA_Y + lado - p;
            return new int[] {cx + d - 9, y - 14, cx + d + 9, y + 14};
        }
        if (veiculo.getDirecao() == Direcao.LESTE) {
            int x = ConfiguracaoTrafficLab.MAPA_X + lado - p;
            return new int[] {x - 14, cy - d - 9, x + 14, cy - d + 9};
        }
        int x = ConfiguracaoTrafficLab.MAPA_X + p;
        return new int[] {x - 14, cy + d - 9, x + 14, cy + d + 9};
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
        verificacoes++;
    }
}
