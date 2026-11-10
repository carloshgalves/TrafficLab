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
 * Infraestrutura gráfica fornecida aos alunos.
 * Esta etapa contém o relógio e os controles, ainda sem regras de trânsito.
 */
// Este painel é temporário e não deve ser serializado.
@SuppressWarnings("serial")
public final class PainelTransito extends JPanel {
    private static final Color GRAMA = new Color(155, 187, 160);
    private static final Color ASFALTO = new Color(70, 77, 84);
    private static final Color FAIXA = new Color(245, 245, 239);
    private static final Color SINAL_DESLIGADO = new Color(145, 149, 155);

    private final MotorSimulacao motor;
    private final JButton iniciar = new JButton("Iniciar");
    private final JButton pausar = new JButton("Pausar");
    private final JButton passo = new JButton("Passo");
    private final JButton reiniciar = new JButton("Reiniciar");

    public PainelTransito() {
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

    /** A implementação das regras virá nas aulas seguintes. */
    private void atualizarCenario() {
        // Nenhum Semaforo, ControladorTrafego ou Veiculo foi implementado nesta etapa.
    }

    private void reiniciarCenario() {
        // Quando houver objetos do domínio, serão recriados aqui pela infraestrutura.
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

        // Representações neutras; as cores reais virão de objetos Semaforo.
        desenharSinalDesligado(g, centroX - metade - 27, centroY - metade - 27);
        desenharSinalDesligado(g, centroX + metade + 27, centroY - metade - 27);
        desenharSinalDesligado(g, centroX - metade - 27, centroY + metade + 27);
        desenharSinalDesligado(g, centroX + metade + 27, centroY + metade + 27);
    }

    private void desenharSinalDesligado(Graphics2D g, int x, int y) {
        g.setColor(new Color(33, 40, 46));
        g.fillOval(x - 10, y - 10, 20, 20);
        g.setColor(SINAL_DESLIGADO);
        g.fillOval(x - 6, y - 6, 12, 12);
    }

    private void desenharPainelDeOrientacao(Graphics2D g) {
        int esquerda = ConfiguracaoTrafficLab.MAPA_X
                + ConfiguracaoTrafficLab.MAPA_TAMANHO + 35;
        g.setColor(new Color(33, 41, 49));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 23));
        g.drawString("TrafficLab", esquerda, 75);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.drawString("Infraestrutura gráfica", esquerda, 112);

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
        g.drawString("Semáforos: aguardando POO", esquerda, 263);
        g.drawString("Veículos: não implementados", esquerda, 291);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g.drawString("Controles do relógio", esquerda, 335);
        g.drawString("A lógica de trânsito virá", esquerda, 475);
        g.drawString("nas próximas etapas.", esquerda, 493);
    }
}
