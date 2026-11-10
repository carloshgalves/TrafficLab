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
        testarCenarioLongo();
        testarReinicioDeterministico();
        testarUsoInvalido();
        System.out.println("OK: " + verificacoes + " verificações de segurança no cruzamento.");
    }

    private static void testarCenarioLongo() {
        ControladorTrafego controlador = new ControladorTrafego();
        CenarioVeiculos cenario = new CenarioVeiculos(true);
        Map<Veiculo, Integer> posicoes = new IdentityHashMap<>();
        int passagensNS = 0;
        int passagensLO = 0;
        int esperas = 0;
        int maiorQuantidade = 0;
        boolean houveTravessiaDuranteVermelhoDepoisDeEntrar = false;
        for (int passo = 1; passo <= 14000; passo++) { // 500 ciclos completos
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
        ControladorTrafego controlador = new ControladorTrafego();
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
