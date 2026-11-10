import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Testes de integração: a cor vista na tela precisa vir de Semaforo.getEstado(). */
public final class SemaforoInterfaceTest {
    private static int verificacoes;

    private SemaforoInterfaceTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(SemaforoInterfaceTest::testar);
        System.out.println("OK: " + verificacoes + " verificacoes visuais do CP3 passaram.");
    }

    private static void testar() {
        PainelTransito painel = new PainelTransito(true);
        painel.setSize(painel.getPreferredSize());
        JPanel controles = (JPanel) painel.getComponent(0);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);

        int xCentro = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int yCentro = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int deslocamento = ConfiguracaoTrafficLab.LARGURA_VIA / 2 + 27;
        int norteX = xCentro - deslocamento;
        int norteY = yCentro - deslocamento;
        int lesteX = xCentro + deslocamento;
        int lesteY = yCentro - deslocamento;
        int oesteX = xCentro - deslocamento;
        int oesteY = yCentro + deslocamento;
        int sulX = xCentro + deslocamento;
        int sulY = yCentro + deslocamento;
        int verde = rgb(55, 190, 105);
        int amarelo = rgb(237, 188, 52);
        int vermelho = rgb(213, 66, 65);

        BufferedImage inicial = renderizar(painel);
        verificar(cor(inicial, norteX, norteY) == verde, "norte inicia verde");
        verificar(cor(inicial, sulX, sulY) == verde, "sul inicia verde");
        verificar(cor(inicial, lesteX, lesteY) == vermelho, "leste inicia vermelho");
        verificar(cor(inicial, oesteX, oesteY) == vermelho, "oeste inicia vermelho");
        for (int i = 0; i < 8; i++) passo.doClick(0);
        BufferedImage aposOitoPassos = renderizar(painel);
        verificar(cor(aposOitoPassos, norteX, norteY) == amarelo, "norte ficou amarelo depois de oito passos");
        verificar(cor(aposOitoPassos, sulX, sulY) == verde, "sul ainda verde no oitavo passo");
        verificar(cor(aposOitoPassos, lesteX, lesteY) == vermelho, "leste ainda vermelho");
        for (int i = 0; i < 4; i++) passo.doClick(0);
        BufferedImage aposDozePassos = renderizar(painel);
        verificar(cor(aposDozePassos, sulX, sulY) == amarelo, "sul amarelo depois de doze passos");
        verificar(cor(aposDozePassos, lesteX, lesteY) == vermelho, "leste aguarda o passo 16");
        for (int i = 0; i < 4; i++) passo.doClick(0);
        BufferedImage aposDezesseisPassos = renderizar(painel);
        verificar(cor(aposDezesseisPassos, lesteX, lesteY) == verde, "leste verde no passo 16");
        verificar(cor(aposDezesseisPassos, oesteX, oesteY) == vermelho, "oeste ainda vermelho no passo 16");
        for (int i = 0; i < 4; i++) passo.doClick(0);
        BufferedImage aposVintePassos = renderizar(painel);
        verificar(cor(aposVintePassos, oesteX, oesteY) == verde, "oeste verde no passo 20");
        reiniciar.doClick(0);
        BufferedImage reiniciado = renderizar(painel);
        verificar(cor(reiniciado, norteX, norteY) == verde, "reiniciar restaura norte verde");
        verificar(cor(reiniciado, lesteX, lesteY) == vermelho, "reiniciar restaura leste vermelho");
    }

    private static BufferedImage renderizar(PainelTransito painel) {
        BufferedImage imagem = new BufferedImage(
                ConfiguracaoTrafficLab.LARGURA_JANELA, ConfiguracaoTrafficLab.ALTURA_JANELA,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = imagem.createGraphics();
        try {
            painel.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return imagem;
    }

    private static int cor(BufferedImage imagem, int x, int y) {
        return imagem.getRGB(x, y) & 0xFFFFFF;
    }

    private static int rgb(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    private static void verificar(boolean verdadeiro, String descricao) {
        if (!verdadeiro) throw new AssertionError(descricao);
        verificacoes++;
    }
}
