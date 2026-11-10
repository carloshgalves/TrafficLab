/**
 * Um semáforo guarda seu próprio estado.
 * A coordenação de vários semáforos será assunto da Aula 4.
 */
public class Semaforo {
    private EstadoSemaforo estado;

    public Semaforo(EstadoSemaforo estadoInicial) {
        if (estadoInicial == null) {
            throw new IllegalArgumentException("O estado do semaforo nao pode ser nulo.");
        }
        estado = estadoInicial;
    }

    public EstadoSemaforo getEstado() {
        return estado;
    }

    public void setEstado(EstadoSemaforo novoEstado) {
        if (novoEstado == null) {
            throw new IllegalArgumentException("O estado do semaforo nao pode ser nulo.");
        }
        estado = novoEstado;
    }

    /** Executa uma transição: VERDE -> AMARELO -> VERMELHO -> VERDE. */
    public void avancar() {
        if (estado == EstadoSemaforo.VERDE) {
            estado = EstadoSemaforo.AMARELO;
        } else if (estado == EstadoSemaforo.AMARELO) {
            estado = EstadoSemaforo.VERMELHO;
        } else {
            estado = EstadoSemaforo.VERDE;
        }
    }
}
