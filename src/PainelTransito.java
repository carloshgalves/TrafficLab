import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Interface pronta: mostra o controlador (Aula 4) ou a demonstracao da Aula 3.
 * Os alunos nao precisam implementar Swing ou o relogio.
 */
@SuppressWarnings("serial")
public final class PainelTransito extends JPanel {
    private static final Color GRAMA = new Color(155, 187, 160);
    private static final Color ASFALTO = new Color(70, 77, 84);
    private static final Color FAIXA = new Color(245, 245, 239);
    private static final Color SINAL_DESLIGADO = new Color(145, 149, 155);
    private static final Color SINAL_VERDE = new Color(55, 190, 105);
    private static final Color SINAL_AMARELO = new Color(237, 188, 52);
    private static final Color SINAL_VERMELHO = new Color(213, 66, 65);

    private final boolean modoAula3;
    private final TesteSemaforo demonstracao;
    private final ControladorTrafego controlador;
    private final MotorSimulacao motor;
    private final JButton iniciar = new JButton("Iniciar");
    private final JButton pausar = new JButton("Pausar");
    private final JButton passo = new JButton("Passo");
    private final JButton reiniciar = new JButton("Reiniciar");

    public PainelTransito() {
        this(false);
    }

    /** O modo alternativo existe apenas para revisar a aula anterior. */
    public PainelTransito(boolean modoAula3) {
        this.modoAula3 = modoAula3;
        demonstracao = modoAula3 ? new TesteSemaforo() : null;
        controlador = modoAula3 ? null : new ControladorTrafego();
        setBackground(new Color(246, 247, 248));
        setPreferredSize(new Dimension(
                ConfiguracaoTrafficLab.LARGURA_JANELA,
                ConfiguracaoTrafficLab.ALTURA_JANELA));
        setLayout(null);
        motor = new MotorSimulacao(this::atualizarCenario, this::reiniciarCenario, this::atualizarTela);

        JPanel controles = new JPanel(new GridLayout(2, 2, 8, 8));
        controles.setOpaque(false);
        controles.setBounds(599, 350, 280, 88);
        controles.add(iniciar);
        controles.add(pausar);
        controles.add(passo);
        controles.add(reiniciar);
        add(controles);

        iniciar.addActionListener(evento -> motor.iniciar());
        pausar.addActionListener(evento -> motor.pausar());
        passo.addActionListener(evento -> motor.avancarUmPasso());
        reiniciar.addActionListener(evento -> motor.reiniciar());
        atualizarBotoes();
    }

    private void atualizarCenario() {
        if (modoAula3) {
            demonstracao.atualizar();
        } else {
            controlador.atualizar();
        }
    }

    private void reiniciarCenario() {
        if (modoAula3) {
            demonstracao.reiniciar();
        } else {
            controlador.reiniciar();
        }
    }

    private void atualizarTela() {
        atualizarBotoes();
        repaint();
    }

    private void atualizarBotoes() {
        boolean comErro = motor.getUltimaFalha() != null;
        iniciar.setEnabled(!motor.isExecutando() && !comErro);
        pausar.setEnabled(motor.isExecutando());
        passo.setEnabled(!comErro);
        reiniciar.setEnabled(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            desenharCruzamento(g);
            desenharPainelDeOrientacao(g);
        } finally {
            g.dispose();
        }
    }

    private void desenharCruzamento(Graphics2D g) {
        int x = ConfiguracaoTrafficLab.MAPA_X;
        int y = ConfiguracaoTrafficLab.MAPA_Y;
        int lado = ConfiguracaoTrafficLab.MAPA_TAMANHO;
        int via = ConfiguracaoTrafficLab.LARGURA_VIA;
        int centroX = x + lado / 2;
        int centroY = y + lado / 2;
        int metade = via / 2;

        g.setColor(GRAMA);
        g.fillRoundRect(x, y, lado, lado, 12, 12);
        g.setColor(ASFALTO);
        g.fillRect(centroX - metade, y, via, lado);
        g.fillRect(x, centroY - metade, lado, via);
        g.setColor(new Color(234, 203, 106));
        g.setStroke(new BasicStroke(3));
        for (int valor = 12; valor < lado; valor += 28) {
            if (Math.abs(valor - lado / 2) > metade + 20) {
                g.drawLine(centroX, y + valor, centroX, y + valor + 12);
                g.drawLine(x + valor, centroY, x + valor + 12, centroY);
            }
        }

        g.setColor(FAIXA);
        g.setStroke(new BasicStroke(4));
        g.drawLine(centroX - metade + 4, centroY - metade - 17,
                centroX + metade - 4, centroY - metade - 17);
        g.drawLine(centroX - metade + 4, centroY + metade + 17,
                centroX + metade - 4, centroY + metade + 17);
        g.drawLine(centroX - metade - 17, centroY - metade + 4,
                centroX - metade - 17, centroY + metade - 4);
        g.drawLine(centroX + metade + 17, centroY - metade + 4,
                centroX + metade + 17, centroY + metade - 4);

        // As posições já homologadas são preservadas nas duas demonstrações.
        desenharSemaforo(g, estadoDe(Direcao.NORTE), centroX - metade - 27, centroY - metade - 27, "N");
        desenharSemaforo(g, estadoDe(Direcao.LESTE), centroX + metade + 27, centroY - metade - 27, "L");
        desenharSemaforo(g, estadoDe(Direcao.OESTE), centroX - metade - 27, centroY + metade + 27, "O");
        desenharSemaforo(g, estadoDe(Direcao.SUL), centroX + metade + 27, centroY + metade + 27, "S");
    }

    private EstadoSemaforo estadoDe(Direcao direcao) {
        if (!modoAula3) {
            return controlador.getEstado(direcao);
        }
        if (direcao == Direcao.NORTE) {
            return demonstracao.getNorte().getEstado();
        }
        if (direcao == Direcao.SUL) {
            return demonstracao.getSul().getEstado();
        }
        if (direcao == Direcao.LESTE) {
            return demonstracao.getLeste().getEstado();
        }
        return demonstracao.getOeste().getEstado();
    }

    private void desenharSemaforo(Graphics2D g, EstadoSemaforo estado, int x, int y, String nome) {
        g.setColor(new Color(33, 40, 46));
        g.fillOval(x - 10, y - 10, 20, 20);
        g.setColor(corDoEstado(estado));
        g.fillOval(x - 6, y - 6, 12, 12);
        g.setColor(new Color(33, 40, 46));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.drawString(nome, x + 12, y + 4);
    }

    private Color corDoEstado(EstadoSemaforo estado) {
        if (estado == EstadoSemaforo.VERMELHO) {
            return SINAL_VERMELHO;
        }
        if (estado == EstadoSemaforo.AMARELO) {
            return SINAL_AMARELO;
        }
        if (estado == EstadoSemaforo.VERDE) {
            return SINAL_VERDE;
        }
        return SINAL_DESLIGADO; // Estado ainda não implementado no exercício.
    }

    private String nomeDoEstado(Direcao direcao) {
        EstadoSemaforo estado = estadoDe(direcao);
        return estado == null ? "PENDENTE" : estado.name();
    }

    private void desenharPainelDeOrientacao(Graphics2D g) {
        int esquerda = ConfiguracaoTrafficLab.MAPA_X
                + ConfiguracaoTrafficLab.MAPA_TAMANHO + 35;
        g.setColor(new Color(33, 41, 49));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
        g.drawString("TrafficLab", esquerda, 75);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.drawString(modoAula3 ? "Aula 3: Semáforo e objetos" : "Aula 4: Controlador de tráfego", esquerda, 112);

        String estado;
        if (motor.getUltimaFalha() != null) {
            estado = "Erro (corrija e reinicie)";
        } else if (motor.isExecutando()) {
            estado = "Executando";
        } else if (motor.getPassosExecutados() == 0) {
            estado = "Pronto";
        } else {
            estado = "Pausado";
        }
        g.drawString("Estado: " + estado, esquerda, 161);
        g.drawString("Passos: " + motor.getPassosExecutados(), esquerda, 190);
        g.drawString(String.format(java.util.Locale.ROOT, "Tempo lógico: %.2f s",
                motor.getTempoSimuladoMillis() / 1000.0), esquerda, 219);
        g.drawString("Norte: " + nomeDoEstado(Direcao.NORTE), esquerda, 255);
        g.drawString("Sul: " + nomeDoEstado(Direcao.SUL), esquerda, 279);
        g.drawString("Leste: " + nomeDoEstado(Direcao.LESTE), esquerda, 303);
        g.drawString("Oeste: " + nomeDoEstado(Direcao.OESTE), esquerda, 327);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        if (modoAula3) {
            g.drawString("Semáforos sem coordenação.", esquerda, 477);
            g.drawString("Conflitos são possíveis (Aula 4).", esquerda, 497);
        } else {
            g.drawString("Fase: " + controlador.getFase().name(), esquerda, 466);
            g.drawString("Eixos conflitantes não ficam verdes", esquerda, 497);
            g.drawString("ao mesmo tempo.", esquerda, 516);
        }
        g.drawString("Veículos: Aula 5.", esquerda, 551);
    }
}
