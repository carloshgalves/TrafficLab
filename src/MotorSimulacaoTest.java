import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Testes do motor sem abrir a janela: passos determinísticos e um ciclo real do temporizador. */
public final class MotorSimulacaoTest {
    private static int testes;

    private MotorSimulacaoTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            testarPassosPausaEReinicio();
            testarPassoDuranteExecucao();
            testarFalhaDeAtualizacao();
            testarFalhaDeReinicio();
            testarParametrosObrigatorios();
            testarBotoes();
        });
        testarRelogioAutomatico();
        System.out.println("OK: " + testes + " verificações do motor passaram.");
    }

    private static void testarPassosPausaEReinicio() {
        AtomicInteger atualizacoes = new AtomicInteger();
        AtomicInteger reinicios = new AtomicInteger();
        AtomicInteger notificacoes = new AtomicInteger();
        MotorSimulacao motor = new MotorSimulacao(
                atualizacoes::incrementAndGet, reinicios::incrementAndGet, notificacoes::incrementAndGet);

        verificar(!motor.isExecutando(), "começa pausado");
        verificar(motor.getPassosExecutados() == 0, "contador começa em zero");
        verificar(motor.getTempoSimuladoMillis() == 0, "tempo começa em zero");
        motor.avancarUmPasso();
        motor.avancarUmPasso();
        verificar(atualizacoes.get() == 2, "um callback por passo");
        verificar(motor.getPassosExecutados() == 2, "dois passos executados");
        verificar(motor.getTempoSimuladoMillis() == 500, "tempo lógico deriva dos passos");
        verificar(notificacoes.get() == 2, "notifica a tela após cada passo");
        motor.pausar();
        verificar(motor.getPassosExecutados() == 2, "pausar não avança o motor");
        motor.reiniciar();
        verificar(reinicios.get() == 1, "chama ação de reinício");
        verificar(motor.getPassosExecutados() == 0, "zera passos");
        verificar(motor.getTempoSimuladoMillis() == 0, "zera tempo simulado");
        verificar(!motor.isExecutando(), "reinício não começa a rodar");
        verificar(notificacoes.get() == 3, "notifica após reiniciar");
        motor.encerrar();
    }

    private static void testarPassoDuranteExecucao() {
        AtomicInteger atualizacoes = new AtomicInteger();
        MotorSimulacao motor = new MotorSimulacao(atualizacoes::incrementAndGet, () -> {}, () -> {});
        motor.iniciar();
        verificar(motor.isExecutando(), "iniciar ativa temporizador");
        motor.iniciar();
        verificar(motor.isExecutando(), "iniciar novamente é idempotente");
        motor.avancarUmPasso();
        verificar(!motor.isExecutando(), "passo durante execução pausa");
        verificar(motor.getPassosExecutados() == 1, "passo manual avança uma vez");
        verificar(atualizacoes.get() == 1, "callback de passo manual uma vez");
        motor.iniciar();
        motor.pausar();
        verificar(!motor.isExecutando(), "pausar interrompe temporizador");
        verificar(motor.getPassosExecutados() == 1, "nenhum passo automático no teste sincrônico");
        motor.encerrar();
    }

    private static void testarFalhaDeAtualizacao() {
        AtomicInteger execucoes = new AtomicInteger();
        MotorSimulacao motor = new MotorSimulacao(() -> {
            execucoes.incrementAndGet();
            throw new IllegalArgumentException("erro intencional de teste");
        }, () -> {}, () -> {});
        motor.iniciar();
        String saidaErro = capturarSaidaDeErro(motor::avancarUmPasso);
        verificar(saidaErro.contains("erro intencional de teste"), "erro explicado no console");
        verificar(!motor.isExecutando(), "falha pausa o motor");
        verificar(motor.getUltimaFalha() instanceof IllegalArgumentException, "erro fica consultável");
        verificar(motor.getPassosExecutados() == 0, "passo com falha não é contabilizado");
        motor.avancarUmPasso();
        motor.iniciar();
        verificar(execucoes.get() == 1, "não repete erro até reiniciar");
        verificar(!motor.isExecutando(), "iniciar com erro é bloqueado");
        motor.reiniciar();
        verificar(motor.getUltimaFalha() == null, "reiniciar limpa falha");
        motor.encerrar();
    }

    private static void testarFalhaDeReinicio() {
        MotorSimulacao motor = new MotorSimulacao(() -> {}, () -> {
            throw new IllegalStateException("falha no reset");
        }, () -> {});
        motor.avancarUmPasso();
        String saidaErro = capturarSaidaDeErro(motor::reiniciar);
        verificar(saidaErro.contains("falha no reset"), "falha de reinício explicada no console");
        verificar(motor.getUltimaFalha() instanceof IllegalStateException, "falha no reset é visível");
        verificar(motor.getPassosExecutados() == 0, "reset falho mantém contador zerado");
        verificar(!motor.isExecutando(), "reset falho não ativa timer");
        motor.encerrar();
    }

    private static void testarParametrosObrigatorios() {
        try {
            new MotorSimulacao(null, () -> {}, () -> {});
            throw new AssertionError("atualização nula deveria falhar");
        } catch (NullPointerException esperado) {
            testes++;
        }
    }

    private static String capturarSaidaDeErro(Runnable acao) {
        PrintStream original = System.err;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream captura = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setErr(captura);
            try {
                acao.run();
            } finally {
                System.setErr(original);
            }
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static void testarBotoes() {
        PainelTransito painel = new PainelTransito();
        JPanel controles = (JPanel) painel.getComponent(0);
        verificar(controles.getComponentCount() == 4, "quatro controles no painel");
        JButton iniciar = (JButton) controles.getComponent(0);
        JButton pausar = (JButton) controles.getComponent(1);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);
        verificar(iniciar.isEnabled() && !pausar.isEnabled(), "controles em estado inicial correto");
        passo.doClick();
        verificar(iniciar.isEnabled() && !pausar.isEnabled(), "passo mantém simulação pausada");
        iniciar.doClick();
        verificar(!iniciar.isEnabled() && pausar.isEnabled(), "iniciar alterna controles");
        pausar.doClick();
        verificar(iniciar.isEnabled() && !pausar.isEnabled(), "pausar alterna controles");
        reiniciar.doClick();
        verificar(iniciar.isEnabled() && passo.isEnabled(), "reiniciar habilita controles");
    }

    private static void testarRelogioAutomatico() throws Exception {
        CountDownLatch atualizou = new CountDownLatch(1);
        AtomicReference<MotorSimulacao> ref = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            MotorSimulacao motor = new MotorSimulacao(atualizou::countDown, () -> {}, () -> {});
            ref.set(motor);
            motor.iniciar();
        });
        boolean ocorreu = atualizou.await(2, TimeUnit.SECONDS);
        SwingUtilities.invokeAndWait(() -> {
            ref.get().pausar();
            verificar(!ref.get().isExecutando(), "relógio automático para com pausar");
        });
        verificar(ocorreu, "relógio automático disparou uma atualização real");
        verificar(ref.get().getPassosExecutados() >= 1, "relógio incrementou contador");
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        testes++;
    }
}
