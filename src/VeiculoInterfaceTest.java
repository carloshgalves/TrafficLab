import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Confere que os veículos aparecem nas posições vindas de seus objetos. */
public final class VeiculoInterfaceTest {
    private static int verificacoes;

    private VeiculoInterfaceTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(VeiculoInterfaceTest::testar);
        System.out.println("OK: " + verificacoes + " verificações visuais dos veículos passaram.");
    }

    private static void testar() {
        PainelTransito painel = new PainelTransito(5);
        painel.setSize(painel.getPreferredSize());
        JPanel controles = (JPanel) painel.getComponent(0);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);
        int cx = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int cy = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int deslocamento = ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int norteX = cx - deslocamento;
        int norteY = ConfiguracaoTrafficLab.MAPA_Y + 22 - 10;
        int sulX = cx + deslocamento;
        int sulY = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO - 22 - 10;
        int lesteX = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO - 22 - 11;
        int lesteY = cy - deslocamento;
        int oesteX = ConfiguracaoTrafficLab.MAPA_X + 22 - 11;
        int oesteY = cy + deslocamento;

        BufferedImage antes = desenhar(painel);
        verificar(pixel(antes, norteX, norteY) != 0x3E97D2, "antes não há carro azul");
        passo.doClick(0);
        BufferedImage inicial = desenhar(painel);
        verificar(pixel(inicial, norteX, norteY) == 0x3E97D2, "carro norte é azul");
        verificar(pixel(inicial, sulX, sulY) == 0xDC9040, "carro sul é laranja");
        verificar(pixel(inicial, lesteX, lesteY) != 0x9168C9, "leste ainda não gerado");
        for (int i = 0; i < 24; i++) {
            passo.doClick(0);
        }
        BufferedImage comQuatro = desenhar(painel);
        verificar(pixel(comQuatro, lesteX, lesteY) == 0x9168C9, "carro leste é roxo");
        verificar(pixel(comQuatro, oesteX, oesteY) == 0x3CB29D, "carro oeste é verde-água");
        reiniciar.doClick(0);
        BufferedImage reiniciado = desenhar(painel);
        verificar(pixel(reiniciado, lesteX, lesteY) != 0x9168C9, "reiniciar remove leste");
        verificar(pixel(reiniciado, norteX, norteY) != 0x3E97D2, "reiniciar remove norte");

        PainelTransito aula4 = new PainelTransito(4);
        aula4.setSize(aula4.getPreferredSize());
        JPanel c4 = (JPanel) aula4.getComponent(0);
        JButton passo4 = (JButton) c4.getComponent(2);
        for (int i = 0; i < 25; i++) {
            passo4.doClick(0);
        }
        verificar(pixel(desenhar(aula4), lesteX, lesteY) != 0x9168C9,
                "modo Aula 4 continua sem veículos");
    }

    private static BufferedImage desenhar(PainelTransito painel) {
        BufferedImage imagem = new BufferedImage(ConfiguracaoTrafficLab.LARGURA_JANELA,
                ConfiguracaoTrafficLab.ALTURA_JANELA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagem.createGraphics();
        try {
            painel.paint(g);
        } finally {
            g.dispose();
        }
        return imagem;
    }

    private static int pixel(BufferedImage imagem, int x, int y) {
        return imagem.getRGB(x, y) & 0xFFFFFF;
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
        verificacoes++;
    }
}
