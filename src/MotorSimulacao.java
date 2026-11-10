import java.util.Objects;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Relógio e controles da simulação. Infraestrutura entregue pronta ao estudante.
 *
 * Não define estados de semáforo ou comportamentos de veículos: a cada passo
 * chama a ação recebida. Todas as operações ocorrem na thread gráfica Swing.
 */
public final class MotorSimulacao {
    /** Duração simulada por passo e intervalo do relógio da tela. */
    public static final int INTERVALO_MS = 250;

    private final Runnable atualizarCenario;
    private final Runnable reiniciarCenario;
    private final Runnable notificarMudanca;
    private final Timer relogio;
    private long passos;
    private RuntimeException ultimaFalha;

    public MotorSimulacao(Runnable atualizarCenario, Runnable reiniciarCenario, Runnable notificarMudanca) {
        this.atualizarCenario = Objects.requireNonNull(atualizarCenario, "atualizarCenario");
        this.reiniciarCenario = Objects.requireNonNull(reiniciarCenario, "reiniciarCenario");
        this.notificarMudanca = Objects.requireNonNull(notificarMudanca, "notificarMudanca");
        relogio = new Timer(INTERVALO_MS, evento -> executarPasso());
        relogio.setInitialDelay(INTERVALO_MS);
        relogio.setCoalesce(true);
    }

    public void iniciar() {
        exigirThreadGrafica();
        if (!relogio.isRunning() && ultimaFalha == null) {
            relogio.start();
            notificarMudanca.run();
        }
    }

    public void pausar() {
        exigirThreadGrafica();
        if (relogio.isRunning()) {
            relogio.stop();
            notificarMudanca.run();
        }
    }

    /** Um clique em Passo pausa a execução automática e avança exatamente um passo. */
    public void avancarUmPasso() {
        exigirThreadGrafica();
        relogio.stop();
        if (ultimaFalha == null) {
            executarPasso();
        } else {
            notificarMudanca.run();
        }
    }

    /** Volta para o instante inicial, sem retomar automaticamente a execução. */
    public void reiniciar() {
        exigirThreadGrafica();
        relogio.stop();
        passos = 0;
        ultimaFalha = null;
        try {
            reiniciarCenario.run();
        } catch (RuntimeException erro) {
            registrarFalha(erro);
        }
        notificarMudanca.run();
    }

    public boolean isExecutando() {
        return relogio.isRunning();
    }

    public long getPassosExecutados() {
        return passos;
    }

    public long getTempoSimuladoMillis() {
        return passos * INTERVALO_MS;
    }

    /** Retorna null quando não há erro. Após uma falha, apenas Reiniciar libera novos passos. */
    public RuntimeException getUltimaFalha() {
        return ultimaFalha;
    }

    /** Interrompe o temporizador, por exemplo, quando a janela é encerrada. */
    public void encerrar() {
        exigirThreadGrafica();
        relogio.stop();
    }

    private void executarPasso() {
        exigirThreadGrafica();
        if (ultimaFalha != null) {
            relogio.stop();
            return;
        }
        try {
            atualizarCenario.run();
            passos++;
        } catch (RuntimeException erro) {
            relogio.stop();
            registrarFalha(erro);
        }
        notificarMudanca.run();
    }

    private void registrarFalha(RuntimeException erro) {
        ultimaFalha = erro;
        System.err.println("TrafficLab: erro durante a simulação. Corrija o código e reinicie.");
        erro.printStackTrace(System.err);
    }

    private static void exigirThreadGrafica() {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Controle o motor pela thread de eventos Swing.");
        }
    }
}
