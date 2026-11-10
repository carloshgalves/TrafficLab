/** Testes simples do objeto que os estudantes construirão na Aula 5. */
public final class VeiculoTest {
    private static int verificacoes;

    private VeiculoTest() {
    }

    public static void main(String[] args) {
        testarMovimentoEIndependencia();
        testarParadaERetomada();
        testarConstrutorInvalido();
        System.out.println("OK: " + verificacoes + " verificações de Veiculo passaram.");
    }

    private static void testarMovimentoEIndependencia() {
        Veiculo primeiro = new Veiculo(Direcao.NORTE, 16, 6);
        Veiculo segundo = new Veiculo(Direcao.LESTE, 5, 3);
        verificar(primeiro.getDirecao() == Direcao.NORTE, "direção de entrada norte");
        verificar(segundo.getDirecao() == Direcao.LESTE, "direção de entrada leste");
        verificar(primeiro.getPosicao() == 16, "posição inicial preservada");
        verificar(primeiro.getVelocidade() == 6, "velocidade preservada");
        verificar(primeiro.isEmMovimento(), "novo veículo começa em movimento");
        primeiro.mover();
        primeiro.mover();
        verificar(primeiro.getPosicao() == 28, "avanço determinístico por passo");
        verificar(segundo.getPosicao() == 5, "outro objeto não foi alterado");
        segundo.mover();
        verificar(segundo.getPosicao() == 8, "outra velocidade é independente");
        verificar(primeiro.getPosicao() == 28, "segundo objeto não altera primeiro");
    }

    private static void testarParadaERetomada() {
        Veiculo veiculo = new Veiculo(Direcao.SUL, 20, 4);
        veiculo.parar();
        verificar(!veiculo.isEmMovimento(), "parar desativa movimento");
        veiculo.mover();
        verificar(veiculo.getPosicao() == 20, "parado não avança");
        veiculo.retomar();
        verificar(veiculo.isEmMovimento(), "retomar ativa movimento");
        veiculo.mover();
        verificar(veiculo.getPosicao() == 24, "retomada preserva velocidade");
    }

    private static void testarConstrutorInvalido() {
        rejeitar(null, 0, 6);
        rejeitar(Direcao.OESTE, -1, 6);
        rejeitar(Direcao.NORTE, 0, 0);
        rejeitar(Direcao.LESTE, 0, -1);
    }

    private static void rejeitar(Direcao direcao, int posicao, int velocidade) {
        try {
            new Veiculo(direcao, posicao, velocidade);
            throw new AssertionError("parâmetros inválidos deveriam ser rejeitados");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        verificacoes++;
    }
}
