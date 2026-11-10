/**
 * Aulas 5 e 6 — EXERCÍCIO: movimento e interação com semáforos.
 * Construtor e consultas são fornecidos para não exigir infraestrutura extra.
 */
public class Veiculo {
    private Direcao direcao;
    private int posicao;
    private int velocidade;
    private boolean emMovimento;

    public Veiculo(Direcao direcao, int posicaoInicial, int velocidade) {
        this.direcao = direcao;
        this.posicao = posicaoInicial;
        this.velocidade = velocidade;
        this.emMovimento = true;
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
        // TODO AULA 5: avançar a posição conforme a velocidade, se em movimento.
    }

    public void parar() {
        // TODO AULA 5: registrar que o veículo parou.
    }

    public void retomar() {
        // TODO AULA 5: permitir que o veículo volte a se mover.
    }

    public void observarSemaforo(ControladorTrafego controlador) {
        // TODO AULA 6: decidir parar ou retomar antes de ultrapassar a linha.
        // Veículo que já entrou no cruzamento deve terminar a travessia.
    }
}
