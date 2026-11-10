import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Testa se a interface mostra as cores decididas pelo ControladorTrafego. */
public final class ControladorInterfaceTest {
    private static int verificacoes;

    private ControladorInterfaceTest() {
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(ControladorInterfaceTest::testar);
        System.out.println("OK: " + verificacoes + " verificacoes visuais do CP4 passaram.");
    }

    private static void testar() {
        PainelTransito painel = new PainelTransito(4);
        painel.setSize(painel.getPreferredSize());
        JPanel controles = (JPanel) painel.getComponent(0);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);
        conferir(painel, EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        avancar(passo, 7);
        conferir(painel, EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        avancar(passo, 1);
        conferir(painel, EstadoSemaforo.AMARELO, EstadoSemaforo.VERMELHO);
        avancar(passo, 4);
        conferir(painel, EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(passo, 2);
        conferir(painel, EstadoSemaforo.VERMELHO, EstadoSemaforo.VERDE);
        avancar(passo, 8);
        conferir(painel, EstadoSemaforo.VERMELHO, EstadoSemaforo.AMARELO);
        avancar(passo, 4);
        conferir(painel, EstadoSemaforo.VERMELHO, EstadoSemaforo.VERMELHO);
        avancar(passo, 2);
        conferir(painel, EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
        reiniciar.doClick(0);
        conferir(painel, EstadoSemaforo.VERDE, EstadoSemaforo.VERMELHO);
    }

    private static void conferir(PainelTransito painel, EstadoSemaforo corNS,
            EstadoSemaforo corLO) {
        BufferedImage imagem = imagem(painel);
        int cx = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int cy = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int d = ConfiguracaoTrafficLab.LARGURA_VIA / 2 + 27;
        verificar(cor(imagem, cx - d, cy - d) == rgb(corNS), "pixel norte: " + corNS);
        verificar(cor(imagem, cx + d, cy + d) == rgb(corNS), "pixel sul: " + corNS);
        verificar(cor(imagem, cx + d, cy - d) == rgb(corLO), "pixel leste: " + corLO);
        verificar(cor(imagem, cx - d, cy + d) == rgb(corLO), "pixel oeste: " + corLO);
    }

    private static BufferedImage imagem(PainelTransito painel) {
        BufferedImage img = new BufferedImage(ConfiguracaoTrafficLab.LARGURA_JANELA,
                ConfiguracaoTrafficLab.ALTURA_JANELA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try { painel.paint(g); } finally { g.dispose(); }
        return img;
    }

    private static int cor(BufferedImage img, int x, int y) {
        return img.getRGB(x, y) & 0xFFFFFF;
    }

    private static int rgb(EstadoSemaforo cor) {
        if (cor == EstadoSemaforo.VERDE) return 0x37BE69;
        if (cor == EstadoSemaforo.AMARELO) return 0xEDBC34;
        return 0xD54241;
    }

    private static void avancar(JButton botao, int passos) {
        for (int i = 0; i < passos; i++) botao.doClick(0);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }
}
