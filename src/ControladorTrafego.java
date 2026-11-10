/**
 * Coordena os quatro semáforos do cruzamento. Atividade da Aula 4.
 * Não faz desenhos nem controla veículos.
 */
public class ControladorTrafego {
    private static final int PASSOS_VERDE = 8;
    private static final int PASSOS_AMARELO = 4;
    private static final int PASSOS_TODOS_VERMELHOS = 2;

    private final Semaforo norte = new Semaforo(EstadoSemaforo.VERMELHO);
    private final Semaforo sul = new Semaforo(EstadoSemaforo.VERMELHO);
    private final Semaforo leste = new Semaforo(EstadoSemaforo.VERMELHO);
    private final Semaforo oeste = new Semaforo(EstadoSemaforo.VERMELHO);
    private final int fatorTempo;
    private FaseCruzamento fase;
    private int passosNaFase;

    public ControladorTrafego() {
        this(false);
    }

    /** Infraestrutura: dá mais tempo de observação à Aula 6, sem alterar a Aula 4. */
    public ControladorTrafego(boolean aula6) {
        fatorTempo = aula6 ? 3 : 1;
        fase = FaseCruzamento.NORTE_SUL_VERDE;
        passosNaFase = 0;
        aplicarFase();
    }

    public void reiniciar() {
        fase = FaseCruzamento.NORTE_SUL_VERDE;
        passosNaFase = 0;
        aplicarFase();
    }

    public FaseCruzamento getFase() {
        return fase;
    }

    /** Consulta a cor sem permitir alterar diretamente o semáforo controlado. */
    public EstadoSemaforo getEstado(Direcao direcao) {
        if (direcao == Direcao.NORTE) {
            return norte.getEstado();
        }
        if (direcao == Direcao.SUL) {
            return sul.getEstado();
        }
        if (direcao == Direcao.LESTE) {
            return leste.getEstado();
        }
        if (direcao == Direcao.OESTE) {
            return oeste.getEstado();
        }
        throw new IllegalArgumentException("Direcao desconhecida.");
    }

    /** Um fluxo só é liberado durante a fase VERDE de seu eixo. */
    public boolean fluxoLiberado(Direcao direcao) {
        if (direcao == Direcao.NORTE || direcao == Direcao.SUL) {
            return fase == FaseCruzamento.NORTE_SUL_VERDE;
        }
        if (direcao == Direcao.LESTE || direcao == Direcao.OESTE) {
            return fase == FaseCruzamento.LESTE_OESTE_VERDE;
        }
        throw new IllegalArgumentException("Direcao desconhecida.");
    }

    /** Executa um passo do tempo lógico, sem temporizador próprio. */
    public void atualizar() {
        passosNaFase++;
        if (passosNaFase >= duracaoDaFase()) {
            avancarFase();
            passosNaFase = 0;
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
        if (fase == FaseCruzamento.NORTE_SUL_VERDE) {
            fase = FaseCruzamento.NORTE_SUL_AMARELO;
        } else if (fase == FaseCruzamento.NORTE_SUL_AMARELO) {
            fase = FaseCruzamento.TODOS_VERMELHOS_1;
        } else if (fase == FaseCruzamento.TODOS_VERMELHOS_1) {
            fase = FaseCruzamento.LESTE_OESTE_VERDE;
        } else if (fase == FaseCruzamento.LESTE_OESTE_VERDE) {
            fase = FaseCruzamento.LESTE_OESTE_AMARELO;
        } else if (fase == FaseCruzamento.LESTE_OESTE_AMARELO) {
            fase = FaseCruzamento.TODOS_VERMELHOS_2;
        } else {
            fase = FaseCruzamento.NORTE_SUL_VERDE;
        }
    }

    private void aplicarFase() {
        EstadoSemaforo corNorteSul = EstadoSemaforo.VERMELHO;
        EstadoSemaforo corLesteOeste = EstadoSemaforo.VERMELHO;
        if (fase == FaseCruzamento.NORTE_SUL_VERDE) {
            corNorteSul = EstadoSemaforo.VERDE;
        } else if (fase == FaseCruzamento.NORTE_SUL_AMARELO) {
            corNorteSul = EstadoSemaforo.AMARELO;
        } else if (fase == FaseCruzamento.LESTE_OESTE_VERDE) {
            corLesteOeste = EstadoSemaforo.VERDE;
        } else if (fase == FaseCruzamento.LESTE_OESTE_AMARELO) {
            corLesteOeste = EstadoSemaforo.AMARELO;
        }
        norte.setEstado(corNorteSul);
        sul.setEstado(corNorteSul);
        leste.setEstado(corLesteOeste);
        oeste.setEstado(corLesteOeste);
    }
}
