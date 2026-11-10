import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;

/** Teste fornecido: a interface abre e desenha mesmo com exercícios pendentes. */
public final class StarterSmokeTest {
    private StarterSmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PainelTransito painel = new PainelTransito(3);
            painel.setSize(painel.getPreferredSize());
            BufferedImage imagem = new BufferedImage(
                    ConfiguracaoTrafficLab.LARGURA_JANELA,
                    ConfiguracaoTrafficLab.ALTURA_JANELA,
                    BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = imagem.createGraphics();
            try {
                painel.paint(g);
            } finally {
                g.dispose();
            }
            if (imagem.getRGB(40, 45) == imagem.getRGB(294, 302)) {
                throw new AssertionError("O desenho das vias não foi renderizado.");
            }
        });
        System.out.println("OK: projeto inicial compila e desenha o cruzamento sem respostas.");
    }
}
