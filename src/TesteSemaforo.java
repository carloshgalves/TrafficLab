/**
 * Demonstração FORNECIDA para a Aula 3. Não é a solução do controlador.
 * Cada objeto muda independentemente para que a turma perceba a necessidade
 * de coordenação entre os sinais, a ser estudada na Aula 4.
 */
public final class TesteSemaforo {
    private Semaforo norte;
    private Semaforo sul;
    private Semaforo leste;
    private Semaforo oeste;
    private int passos;

    public TesteSemaforo() {
        reiniciar();
    }

    public void reiniciar() {
        norte = new Semaforo(EstadoSemaforo.VERDE);
        sul = new Semaforo(EstadoSemaforo.VERDE);
        leste = new Semaforo(EstadoSemaforo.VERMELHO);
        oeste = new Semaforo(EstadoSemaforo.VERMELHO);
        passos = 0;
    }

    public void atualizar() {
        passos++;
        if (passos % 8 == 0) {
            norte.avancar();
        }
        if (passos % 12 == 0) {
            sul.avancar();
        }
        if (passos % 16 == 0) {
            leste.avancar();
        }
        if (passos % 20 == 0) {
            oeste.avancar();
        }
    }

    public Semaforo getNorte() {
        return norte;
    }

    public Semaforo getSul() {
        return sul;
    }

    public Semaforo getLeste() {
        return leste;
    }

    public Semaforo getOeste() {
        return oeste;
    }
}
