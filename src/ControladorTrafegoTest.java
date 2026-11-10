/** Testes das seis fases do controlador, sem carregar a interface gráfica. */
public final class ControladorTrafegoTest {
    private static int verificacoes;

    private ControladorTrafegoTest() {
    }

    public static void main(String[] args) {
        testarLimitesDasFases();
        testarIsolamentoEConsulta();
        testarCiclosEReinicio();
        System.out.println("OK: " + verificacoes + " verificacoes do controlador passaram.");
    }

    private static void testarLimitesDasFases() {
        ControladorTrafego controlador = new ControladorTrafego();
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_VERDE,
                EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        avancar(controlador, 7);
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_VERDE,
                EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_AMARELO,
                EstadoSemaforo.AMARELO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 3);
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_AMARELO,
                EstadoSemaforo.AMARELO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.TODOS_VERMELHOS_1,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.TODOS_VERMELHOS_1,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.LESTE_OESTE_VERDE,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERDE);
        avancar(controlador, 7);
        verificarFase(controlador, FaseCruzamento.LESTE_OESTE_VERDE,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERDE);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.LESTE_OESTE_AMARELO,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.AMARELO);
        avancar(controlador, 3);
        verificarFase(controlador, FaseCruzamento.LESTE_OESTE_AMARELO,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.AMARELO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.TODOS_VERMELHOS_2,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.TODOS_VERMELHOS_2,
                EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(controlador, 1);
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_VERDE,
                EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
    }

    private static void testarIsolamentoEConsulta() {
        ControladorTrafego primeiro = new ControladorTrafego();
        ControladorTrafego segundo = new ControladorTrafego();
        avancar(primeiro, 14);
        verificar(primeiro.getFase() == FaseCruzamento.LESTE_OESTE_VERDE,
                "primeiro controlador avancou");
        verificar(segundo.getFase() == FaseCruzamento.NORTE_SUL_VERDE,
                "segundo controlador independente");
        verificar(!primeiro.fluxoLiberado(Direcao.NORTE), "norte bloqueado em LO verde");
        verificar(!primeiro.fluxoLiberado(Direcao.SUL), "sul bloqueado em LO verde");
        verificar(primeiro.fluxoLiberado(Direcao.LESTE), "leste liberado");
        verificar(primeiro.fluxoLiberado(Direcao.OESTE), "oeste liberado");
        try {
            primeiro.getEstado(null);
            throw new AssertionError("consultar direcao nula nao deveria ser permitido");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
        try {
            primeiro.fluxoLiberado(null);
            throw new AssertionError("liberar direcao nula nao deveria ser permitido");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
        verificar(primeiro.getFase() == FaseCruzamento.LESTE_OESTE_VERDE,
                "consulta invalida nao altera fase");
    }

    private static void testarCiclosEReinicio() {
        ControladorTrafego controlador = new ControladorTrafego();
        for (int passo = 1; passo <= 2800; passo++) {
            controlador.atualizar();
            boolean ns = controlador.fluxoLiberado(Direcao.NORTE);
            boolean lo = controlador.fluxoLiberado(Direcao.LESTE);
            verificar(!(ns && lo), "nao ha verdes simultaneos no passo " + passo);
            verificar(ns == controlador.fluxoLiberado(Direcao.SUL), "mesmo fluxo NS");
            verificar(lo == controlador.fluxoLiberado(Direcao.OESTE), "mesmo fluxo LO");
            verificar(controlador.getEstado(Direcao.NORTE) == controlador.getEstado(Direcao.SUL),
                    "cores NS iguais");
            verificar(controlador.getEstado(Direcao.LESTE) == controlador.getEstado(Direcao.OESTE),
                    "cores LO iguais");
            verificar(controlador.getEstado(Direcao.NORTE) != EstadoSemaforo.VERDE
                    || controlador.getEstado(Direcao.LESTE) == EstadoSemaforo.VERMELHO,
                    "verde NS tem vermelho LO");
            verificar(controlador.getEstado(Direcao.LESTE) != EstadoSemaforo.VERDE
                    || controlador.getEstado(Direcao.NORTE) == EstadoSemaforo.VERMELHO,
                    "verde LO tem vermelho NS");
            verificar((controlador.getEstado(Direcao.NORTE) == EstadoSemaforo.VERDE) == ns,
                    "liberacao NS corresponde a verde");
            verificar((controlador.getEstado(Direcao.LESTE) == EstadoSemaforo.VERDE) == lo,
                    "liberacao LO corresponde a verde");
            if (passo % 28 == 0) {
                verificar(controlador.getFase() == FaseCruzamento.NORTE_SUL_VERDE,
                        "ciclo completo em 28 passos");
            }
        }
        controlador.reiniciar();
        verificarFase(controlador, FaseCruzamento.NORTE_SUL_VERDE,
                EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        avancar(controlador, 8);
        verificar(controlador.getFase() == FaseCruzamento.NORTE_SUL_AMARELO,
                "contagem reiniciada corretamente");
    }

    private static void verificarFase(ControladorTrafego controlador, FaseCruzamento fase,
            EstadoSemaforo corNS, EstadoSemaforo corLO) {
        verificar(controlador.getFase() == fase, "fase esperada: " + fase);
        verificar(controlador.getEstado(Direcao.NORTE) == corNS, "cor norte: " + fase);
        verificar(controlador.getEstado(Direcao.SUL) == corNS, "cor sul: " + fase);
        verificar(controlador.getEstado(Direcao.LESTE) == corLO, "cor leste: " + fase);
        verificar(controlador.getEstado(Direcao.OESTE) == corLO, "cor oeste: " + fase);
        verificar(controlador.fluxoLiberado(Direcao.NORTE) == (corNS == EstadoSemaforo.VERDE),
                "fluxo NS: " + fase);
        verificar(controlador.fluxoLiberado(Direcao.LESTE) == (corLO == EstadoSemaforo.VERDE),
                "fluxo LO: " + fase);
    }

    private static void avancar(ControladorTrafego controlador, int quantidade) {
        for (int i = 0; i < quantidade; i++) controlador.atualizar();
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }
}
