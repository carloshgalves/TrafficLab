/**
 * Aula 4 — EXERCÍCIO: coordenar quatro objetos Semaforo.
 * Os métodos de consulta e os intervalos já são infraestrutura fornecida.
 */
public class ControladorTrafego {
    private static final int PASSOS_VERDE = 8;
    private static final int PASSOS_AMARELO = 4;
    private static final int PASSOS_TODOS_VERMELHOS = 2;

    private Semaforo norte = new Semaforo(EstadoSemaforo.VERMELHO);
    private Semaforo sul = new Semaforo(EstadoSemaforo.VERMELHO);
    private Semaforo leste = new Semaforo(EstadoSemaforo.VERMELHO);
    private Semaforo oeste = new Semaforo(EstadoSemaforo.VERMELHO);
    private int fatorTempo;
    private FaseCruzamento fase;
    private int passosNaFase;

    public ControladorTrafego() {
        this(false);
    }

    /** Fornecido: a Aula 6 usa uma apresentação mais lenta. */
    public ControladorTrafego(boolean aula6) {
        fatorTempo = aula6 ? 5 : 1;
        // TODO AULA 4: definir a fase inicial e configurar as quatro cores.
    }

    public void reiniciar() {
        passosNaFase = 0;
        // TODO AULA 4: restaurar a primeira fase e os estados dos semáforos.
    }

    public FaseCruzamento getFase() {
        return fase;
    }

    /** Fornecido: a interface recebe apenas a cor, não o objeto interno. */
    public EstadoSemaforo getEstado(Direcao direcao) {
        if (direcao == Direcao.NORTE) return norte.getEstado();
        if (direcao == Direcao.SUL) return sul.getEstado();
        if (direcao == Direcao.LESTE) return leste.getEstado();
        if (direcao == Direcao.OESTE) return oeste.getEstado();
        return null;
    }

    /** Fornecido: as Aulas 5 e 6 consultam se o eixo está verde. */
    public boolean fluxoLiberado(Direcao direcao) {
        if (direcao == Direcao.NORTE || direcao == Direcao.SUL) {
            return fase == FaseCruzamento.NORTE_SUL_VERDE;
        }
        if (direcao == Direcao.LESTE || direcao == Direcao.OESTE) {
            return fase == FaseCruzamento.LESTE_OESTE_VERDE;
        }
        return false;
    }

    /** Fornecido: executa uma transição quando se esgota o intervalo. */
    public void atualizar() {
        passosNaFase++;
        if (passosNaFase >= duracaoDaFase()) {
            passosNaFase = 0;
            avancarFase();
            aplicarFase();
        }
    }

    private int duracaoDaFase() {
        if (fase == FaseCruzamento.NORTE_SUL_VERDE
                || fase == FaseCruzamento.LESTE_OESTE_VERDE) {
            return PASSOS_VERDE * fatorTempo;
        }
        if (fase == FaseCruzamento.NORTE_SUL_AMARELO
                || fase == FaseCruzamento.LESTE_OESTE_AMARELO) {
            return PASSOS_AMARELO * fatorTempo;
        }
        return PASSOS_TODOS_VERMELHOS * fatorTempo;
    }

    private void avancarFase() {
        // TODO AULA 4: decidir qual fase vem depois da atual.
    }

    private void aplicarFase() {
        // TODO AULA 4: definir as cores dos quatro semáforos conforme a fase.
    }
}
