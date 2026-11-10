import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.IdentityHashMap;
import javax.swing.Timer;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Infraestrutura gráfica para demonstrar as Aulas 3 a 6.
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

    private final int aula;
    private final TesteSemaforo demonstracao;
    private final ControladorTrafego controlador;
    private final CenarioVeiculos cenarioVeiculos;
    private final MotorSimulacao motor;
    // Apenas a infraestrutura gráfica: anima entre passos sem mudar a lógica do aluno.
    private final IdentityHashMap<Veiculo, Integer> posicoesAnteriores = new IdentityHashMap<>();
    private final Timer suavizacao = new Timer(50, evento -> repaint());
    private long instantePasso;
    private final JButton iniciar = new JButton("Iniciar");
    private final JButton pausar = new JButton("Pausar");
    private final JButton passo = new JButton("Passo");
    private final JButton reiniciar = new JButton("Reiniciar");

    public PainelTransito() {
        this(6);
    }

    /** Preserva o contrato usado nos testes da Aula 3. */
    public PainelTransito(boolean modoAula3) {
        this(modoAula3 ? 3 : 4);
    }

    /** Escolhe a demonstração: 3 semáforos, 4 controlador, 5 carros livres, 6 obediência. */
    public PainelTransito(int aula) {
        if (aula < 3 || aula > 6) {
            throw new IllegalArgumentException("Aula inválida.");
        }
        this.aula = aula;
        demonstracao = aula == 3 ? new TesteSemaforo() : null;
        controlador = aula == 3 ? null : new ControladorTrafego(aula == 6);
        cenarioVeiculos = aula >= 5 ? new CenarioVeiculos(aula == 6) : null;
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
        if (aula == 3) {
            demonstracao.atualizar();
        } else {
            controlador.atualizar();
            if (aula == 5) {
                cenarioVeiculos.atualizar();
            } else if (aula == 6) {
                posicoesAnteriores.clear();
                for (Veiculo veiculo : cenarioVeiculos.getVeiculos()) {
                    posicoesAnteriores.put(veiculo, veiculo.getPosicao());
                }
                cenarioVeiculos.atualizar(controlador);
                instantePasso = System.nanoTime();
            }
        }
    }

    private void reiniciarCenario() {
        if (aula == 3) {
            demonstracao.reiniciar();
        } else {
            controlador.reiniciar();
            if (aula >= 5) {
                cenarioVeiculos.reiniciar();
            }
            if (aula == 6) {
                posicoesAnteriores.clear();
                instantePasso = 0;
            }
        }
    }

    private void atualizarTela() {
        atualizarBotoes();
        if (aula == 6 && motor.isExecutando()) {
            if (!suavizacao.isRunning()) {
                suavizacao.start();
            }
        } else {
            suavizacao.stop();
        }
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
            if (aula >= 5) {
                desenharVeiculos(g);
            }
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

    /** Converte direção de entrada e posição em coordenadas da tela. */
    private void desenharVeiculos(Graphics2D g) {
        Graphics2D carros = (Graphics2D) g.create();
        try {
            int xMapa = ConfiguracaoTrafficLab.MAPA_X;
            int yMapa = ConfiguracaoTrafficLab.MAPA_Y;
            int lado = ConfiguracaoTrafficLab.MAPA_TAMANHO;
            int centroX = xMapa + lado / 2;
            int centroY = yMapa + lado / 2;
            int deslocamento = ConfiguracaoTrafficLab.LARGURA_VIA / 4;
            carros.clipRect(xMapa, yMapa, lado, lado);

            for (Veiculo veiculo : cenarioVeiculos.getVeiculos()) {
                int posicao = posicaoVisual(veiculo);
                int x;
                int y;
                int largura;
                int altura;
                Direcao direcao = veiculo.getDirecao();

                if (direcao == Direcao.NORTE) {
                    x = centroX - deslocamento;
                    y = yMapa + posicao;
                    largura = 18;
                    altura = 28;
                } else if (direcao == Direcao.SUL) {
                    x = centroX + deslocamento;
                    y = yMapa + lado - posicao;
                    largura = 18;
                    altura = 28;
                } else if (direcao == Direcao.LESTE) {
                    x = xMapa + lado - posicao;
                    y = centroY - deslocamento;
                    largura = 28;
                    altura = 18;
                } else {
                    x = xMapa + posicao;
                    y = centroY + deslocamento;
                    largura = 28;
                    altura = 18;
                }

                if (direcao == Direcao.NORTE) {
                    carros.setColor(new Color(62, 151, 210));
                } else if (direcao == Direcao.SUL) {
                    carros.setColor(new Color(220, 144, 64));
                } else if (direcao == Direcao.LESTE) {
                    carros.setColor(new Color(145, 104, 201));
                } else {
                    carros.setColor(new Color(60, 178, 157));
                }
                carros.fillRoundRect(x - largura / 2, y - altura / 2,
                        largura, altura, 7, 7);
                carros.setColor(new Color(38, 53, 68));
                carros.setStroke(new BasicStroke(1));
                carros.drawRoundRect(x - largura / 2, y - altura / 2,
                        largura, altura, 7, 7);
                carros.setColor(new Color(197, 220, 236));
                if (largura < altura) {
                    carros.fillRoundRect(x - 6, y - 5, 12, 9, 3, 3);
                } else {
                    carros.fillRoundRect(x - 5, y - 6, 9, 12, 3, 3);
                }
            }
        } finally {
            carros.dispose();
        }
    }

    /** Só suaviza durante Iniciar; o comando Passo mostra a posição exata. */
    private int posicaoVisual(Veiculo veiculo) {
        int atual = veiculo.getPosicao();
        if (aula != 6 || !motor.isExecutando() || instantePasso == 0) {
            return atual;
        }
        Integer anterior = posicoesAnteriores.get(veiculo);
        if (anterior == null) {
            return atual; // Veículo recém-criado: surge na entrada, sem teleporte.
        }
        double fracao = (System.nanoTime() - instantePasso)
                / (MotorSimulacao.INTERVALO_MS * 1_000_000.0);
        return interpolarPosicao(anterior, atual, fracao);
    }

    /** Cálculo puro e limitado: o desenho nunca ultrapassa a posição do veículo. */
    static int interpolarPosicao(int anterior, int atual, double fracao) {
        double progresso = Math.max(0.0, Math.min(1.0, fracao));
        return anterior + (int) Math.round((atual - anterior) * progresso);
    }

    private EstadoSemaforo estadoDe(Direcao direcao) {
        if (aula != 3) {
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
        if (aula == 3) {
            g.drawString("Aula 3: Semáforo e objetos", esquerda, 112);
        } else if (aula == 4) {
            g.drawString("Aula 4: Controlador de tráfego", esquerda, 112);
        } else if (aula == 5) {
            g.drawString("Aula 5: Veículos e objetos", esquerda, 112);
        } else {
            g.drawString("Aula 6: Obedecer aos sinais", esquerda, 112);
        }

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
        if (aula == 3) {
            g.drawString("Semáforos sem coordenação.", esquerda, 477);
            g.drawString("Conflitos são possíveis (Aula 4).", esquerda, 497);
            g.drawString("Veículos: Aula 5.", esquerda, 551);
        } else {
            g.drawString("Fase: " + (controlador.getFase() == null ? "PENDENTE" : controlador.getFase().name()), esquerda, 466);
            g.drawString("Eixos conflitantes não ficam verdes", esquerda, 497);
            g.drawString("ao mesmo tempo.", esquerda, 516);
            if (aula >= 5) {
                g.drawString("Veículos ativos: " + cenarioVeiculos.getVeiculos().size(), esquerda, 551);
                if (aula == 5) {
                    g.drawString("Carros ignoram sinais (Aula 6).", esquerda, 574);
                } else {
                    g.drawString("Carros param e retomam no sinal.", esquerda, 574);
                }
            } else {
                g.drawString("Veículos: Aula 5.", esquerda, 551);
            }
        }
    }
}
