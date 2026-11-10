import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Prova visual das posições de parada e da retomada, sem abrir janela. */
public final class ObedienciaInterfaceTest {
    private static int verificacoes;

    private ObedienciaInterfaceTest() {}

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(ObedienciaInterfaceTest::testar);
        System.out.println("OK: " + verificacoes + " verificações visuais do CP6.");
    }

    private static void testar() {
        PainelTransito painel = new PainelTransito(); // padrão: CP6
        painel.setSize(painel.getPreferredSize());
        JPanel controles = (JPanel) painel.getComponent(0);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);
        int centroX = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int centroY = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int yLeste = centroY - ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int xLesteParado = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO
                - (ConfiguracaoTrafficLab.LIMITE_PARADA - 8);
        int xLesteMovido = xLesteParado - 10;
        int xNorte = centroX - ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int yNorteParado = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.LIMITE_PARADA - 8;

        verificar(pixel(imagem(painel), xLesteParado + 10, yLeste) != 0x9168C9,
                "antes de iniciar não há carro roxo na linha");
        avancar(passo, 36);
        verificar(pixel(imagem(painel), xLesteParado + 10, yLeste) == 0x9168C9,
                "leste espera na linha enquanto vermelho");
        avancar(passo, 5);
        verificar(pixel(imagem(painel), xLesteParado + 10, yLeste) == 0x9168C9,
                "continua parado no último passo de todos vermelhos");
        avancar(passo, 1); // passo 42 LO verde
        verificar(pixel(imagem(painel), xLesteMovido + 10, yLeste) == 0x9168C9,
                "leste retoma no verde");
        avancar(passo, 1); // passo 43
        verificar(pixel(imagem(painel), xNorte, yNorteParado + 10) == 0x3E97D2,
                "norte espera na linha durante o vermelho");
        avancar(passo, 40); // passo 83
        verificar(pixel(imagem(painel), xNorte, yNorteParado + 10) == 0x3E97D2,
                "norte continua parado até fim de todos vermelhos");
        avancar(passo, 1); // passo 84 NS verde
        verificar(pixel(imagem(painel), xNorte, yNorteParado + 10) != 0x3E97D2,
                "norte deixou a posição de espera no verde");
        reiniciar.doClick(0);
        verificar(pixel(imagem(painel), xNorte, yNorteParado + 10) != 0x3E97D2,
                "reiniciar remove filas do painel");
        verificar(pixel(imagem(painel), xLesteParado + 10, yLeste) != 0x9168C9,
                "reiniciar remove veículos do painel");
        PainelTransito aula5 = new PainelTransito(5);
        aula5.setSize(aula5.getPreferredSize());
        JPanel c5 = (JPanel) aula5.getComponent(0);
        avancar((JButton) c5.getComponent(2), 12);
        verificar(pixel(imagem(aula5), xLesteParado + 10, yLeste) != 0x9168C9,
                "Aula 5 preserva velocidade e geração próprias");
    }

    private static BufferedImage imagem(PainelTransito painel) {
        BufferedImage img = new BufferedImage(ConfiguracaoTrafficLab.LARGURA_JANELA,
                ConfiguracaoTrafficLab.ALTURA_JANELA, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try { painel.paint(g); } finally { g.dispose(); }
        return img;
    }

    private static int pixel(BufferedImage img, int x, int y) {
        return img.getRGB(x, y) & 0xFFFFFF;
    }

    private static void avancar(JButton botao, int passos) {
        for (int i = 0; i < passos; i++) botao.doClick(0);
    }

    private static void verificar(boolean condicao, String msg) {
        if (!condicao) throw new AssertionError(msg);
        verificacoes++;
    }
}
