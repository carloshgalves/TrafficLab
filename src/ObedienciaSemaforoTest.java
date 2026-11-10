/** Testes de limites e transições da regra simples de entrada no cruzamento. */
public final class ObedienciaSemaforoTest {
    private static int verificacoes;

    private ObedienciaSemaforoTest() {}

    public static void main(String[] args) {
        testarAproximacaoDoVermelho();
        testarLimitesExatos();
        testarRetomada();
        testarTravessiaJaIniciada();
        testarDirecoesEParametroInvalido();
        System.out.println("OK: " + verificacoes + " verificações de obediência ao semáforo.");
    }

    private static void testarAproximacaoDoVermelho() {
        ControladorTrafego controlador = new ControladorTrafego(); // LO vermelho
        Veiculo leste = new Veiculo(Direcao.LESTE, 14, 28);
        for (int i = 0; i < 6; i++) {
            leste.observarSemaforo(controlador);
            leste.mover();
        }
        verificar(leste.getPosicao() == ConfiguracaoTrafficLab.LIMITE_PARADA,
                "aproxima da linha enquanto está vermelho");
        verificar(leste.isEmMovimento(), "ainda se movia antes da linha");
        leste.observarSemaforo(controlador);
        verificar(!leste.isEmMovimento(), "para antes de entrar no vermelho");
        leste.mover();
        verificar(leste.getPosicao() == ConfiguracaoTrafficLab.LIMITE_PARADA,
                "não avança nem um pixel além da linha no vermelho");
    }

    private static void testarLimitesExatos() {
        ControladorTrafego controlador = new ControladorTrafego();
        int limite = ConfiguracaoTrafficLab.LIMITE_PARADA;
        Veiculo noLimite = new Veiculo(Direcao.OESTE, limite, 28);
        noLimite.observarSemaforo(controlador);
        noLimite.mover();
        verificar(noLimite.getPosicao() == limite, "ainda bloqueia exatamente no limite");

        Veiculo aproxima = new Veiculo(Direcao.LESTE, limite - 28, 28);
        aproxima.observarSemaforo(controlador);
        aproxima.mover();
        verificar(aproxima.getPosicao() == limite, "permite chegar ao limite sem ultrapassar");
        aproxima.observarSemaforo(controlador);
        aproxima.mover();
        verificar(aproxima.getPosicao() == limite, "bloqueia próximo passo além do limite");

        Veiculo maisPerto = new Veiculo(Direcao.LESTE, limite - 27, 28);
        maisPerto.observarSemaforo(controlador);
        maisPerto.mover();
        verificar(maisPerto.getPosicao() == limite - 27, "bloqueia se próximo passo cruzaria");
    }

    private static void testarRetomada() {
        ControladorTrafego controlador = new ControladorTrafego();
        Veiculo leste = new Veiculo(Direcao.LESTE, ConfiguracaoTrafficLab.LIMITE_PARADA, 28);
        leste.observarSemaforo(controlador);
        verificar(!leste.isEmMovimento(), "leste para no vermelho inicial");
        for (int i = 0; i < 14; i++) controlador.atualizar();
        verificar(controlador.fluxoLiberado(Direcao.LESTE), "LO verde no passo 14");
        leste.observarSemaforo(controlador);
        verificar(leste.isEmMovimento(), "retoma no verde");
        leste.mover();
        verificar(leste.getPosicao() > ConfiguracaoTrafficLab.LIMITE_PARADA,
                "atravessa a linha ao ser autorizado");
    }

    private static void testarTravessiaJaIniciada() {
        ControladorTrafego controlador = new ControladorTrafego(); // NS verde
        Veiculo norte = new Veiculo(Direcao.NORTE, ConfiguracaoTrafficLab.LIMITE_PARADA, 28);
        norte.observarSemaforo(controlador);
        norte.mover(); // entra no cruzamento
        verificar(norte.getPosicao() > ConfiguracaoTrafficLab.LIMITE_PARADA,
                "norte entrou durante o verde");
        for (int i = 0; i < 8; i++) controlador.atualizar(); // NS amarelo
        verificar(!controlador.fluxoLiberado(Direcao.NORTE), "amarelo não libera novas entradas");
        int antes = norte.getPosicao();
        norte.observarSemaforo(controlador);
        norte.mover();
        verificar(norte.getPosicao() == antes + 28,
                "veículo dentro do cruzamento não congela no amarelo");
        for (int i = 0; i < 4; i++) controlador.atualizar(); // todos vermelhos
        antes = norte.getPosicao();
        norte.observarSemaforo(controlador);
        norte.mover();
        verificar(norte.getPosicao() == antes + 28,
                "veículo dentro do cruzamento não congela no vermelho");
    }

    private static void testarDirecoesEParametroInvalido() {
        ControladorTrafego controlador = new ControladorTrafego();
        for (Direcao direcao : Direcao.values()) {
            Veiculo veiculo = new Veiculo(direcao, ConfiguracaoTrafficLab.LIMITE_PARADA, 28);
            veiculo.observarSemaforo(controlador);
            verificar(veiculo.isEmMovimento() == controlador.fluxoLiberado(direcao),
                    "permissão correta para " + direcao);
        }
        try {
            new Veiculo(Direcao.NORTE, 10, 28).observarSemaforo(null);
            throw new AssertionError("controlador nulo deveria falhar");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
        verificacoes++;
    }
}
