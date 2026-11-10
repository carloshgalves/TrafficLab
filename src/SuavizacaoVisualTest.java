/** Verifica a suavização gráfica sem alterar a lógica do aluno. */
public final class SuavizacaoVisualTest {
    private static int verificacoes;

    private SuavizacaoVisualTest() {
    }

    public static void main(String[] args) {
        verificar(100, 106, 0.0, 100, "início não antecipa o carro");
        verificar(100, 106, 0.25, 102, "primeiro quarto desenha posição intermediária");
        verificar(100, 106, 0.5, 103, "metade desenha posição intermediária");
        verificar(100, 106, 0.75, 105, "três quartos desenha posição intermediária");
        verificar(100, 106, 1.0, 106, "final alcança a posição real");
        verificar(100, 106, -1.0, 100, "não extrapola para trás");
        verificar(100, 106, 2.0, 106, "não extrapola para frente");
        verificar(182, 182, 0.5, 182, "carro parado não oscila");
        verificar(106, 100, 0.5, 103, "funciona no sentido inverso");
        System.out.println("OK: " + verificacoes + " verificações de suavização visual.");
    }

    private static void verificar(int antes, int depois, double progresso,
            int esperado, String descricao) {
        int posicao = PainelTransito.interpolarPosicao(antes, depois, progresso);
        if (posicao != esperado) {
            throw new AssertionError(descricao + ": esperado " + esperado + ", recebido " + posicao);
        }
        verificacoes++;
    }
}
