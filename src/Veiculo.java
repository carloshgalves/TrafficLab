/**
 * Representa um veículo que chega ao cruzamento por uma direção.
 * Aula 5: cada objeto tem sua própria posição e velocidade.
 *
 * Na Aula 6, decide se pode entrar no cruzamento antes de chamar mover().
 */
public class Veiculo {
    private Direcao direcao;
    private int posicao;
    private int velocidade;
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

    /**
     * Aula 6: só bloqueia a entrada quando o próximo movimento cruzaria a linha.
     * Depois que o carro entrou, ele termina a travessia mesmo com sinal fechado.
     */
    public void observarSemaforo(ControladorTrafego controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("Controlador obrigatório.");
        }
        int distanciaAteLinha = ConfiguracaoTrafficLab.LIMITE_PARADA - posicao;
        if (!controlador.fluxoLiberado(direcao)
                && distanciaAteLinha >= 0 && velocidade > distanciaAteLinha) {
            parar();
        } else {
            retomar();
        }
    }

    public void parar() {
        emMovimento = false;
    }

    public void retomar() {
        emMovimento = true;
    }
}
