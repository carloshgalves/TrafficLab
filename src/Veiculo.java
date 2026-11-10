/**
 * Representa um veículo que chega ao cruzamento por uma direção.
 * Aula 5: cada objeto tem sua própria posição e velocidade.
 *
 * Ainda NÃO consulta o semáforo: isso será implementado na Aula 6.
 */
public class Veiculo {
    private final Direcao direcao;
    private int posicao;
    private final int velocidade;
    private boolean emMovimento;

    public Veiculo(Direcao direcao, int posicaoInicial, int velocidade) {
        if (direcao == null || posicaoInicial < 0 || velocidade <= 0) {
            throw new IllegalArgumentException("Direção, posição ou velocidade inválida.");
        }
        this.direcao = direcao;
        posicao = posicaoInicial;
        this.velocidade = velocidade;
        emMovimento = true;
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public int getPosicao() {
        return posicao;
    }

    public int getVelocidade() {
        return velocidade;
    }

    public boolean isEmMovimento() {
        return emMovimento;
    }

    public void mover() {
        if (emMovimento) {
            posicao += velocidade;
        }
    }

    public void parar() {
        emMovimento = false;
    }

    public void retomar() {
        emMovimento = true;
    }
}
