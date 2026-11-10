import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;

/** Teste da infraestrutura gráfica sem abrir uma janela (headless). */
public final class SmokeTest {
    private SmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(SmokeTest::verificar);
        System.out.println("OK: infraestrutura gráfica renderiza sem janela e enumeração possui quatro direções.");
    }

    private static void verificar() {
        PainelTransito painel = new PainelTransito();
        painel.setSize(painel.getPreferredSize());
        BufferedImage imagem = new BufferedImage(
                ConfiguracaoTrafficLab.LARGURA_JANELA,
                ConfiguracaoTrafficLab.ALTURA_JANELA,
                BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D grafico = imagem.createGraphics();
        try {
            painel.paint(grafico);
        } finally {
            grafico.dispose();
        }
        int x = ConfiguracaoTrafficLab.MAPA_X;
        int y = ConfiguracaoTrafficLab.MAPA_Y;
        int meio = ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        if (imagem.getRGB(x + 10, y + 10) == imagem.getRGB(x + meio, y + meio)) {
            throw new AssertionError("A via deve ter cor diferente da área externa.");
        }
        if (Direcao.values().length != 4) {
            throw new AssertionError("São esperados quatro sentidos de deslocamento.");
        }
    }
}
