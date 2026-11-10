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
        PainelTransito painel = new PainelTransito(); // CP6
        painel.setSize(painel.getPreferredSize());
        JPanel controles = (JPanel) painel.getComponent(0);
        JButton passo = (JButton) controles.getComponent(2);
        JButton reiniciar = (JButton) controles.getComponent(3);
        int centroX = ConfiguracaoTrafficLab.MAPA_X + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int centroY = ConfiguracaoTrafficLab.MAPA_Y + ConfiguracaoTrafficLab.MAPA_TAMANHO / 2;
        int yLeste = centroY - ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int xLesteParado = ConfiguracaoTrafficLab.MAPA_X
                + ConfiguracaoTrafficLab.MAPA_TAMANHO - ConfiguracaoTrafficLab.LIMITE_PARADA;
        int xNorte = centroX - ConfiguracaoTrafficLab.LARGURA_VIA / 4;
        int yNorteParado = ConfiguracaoTrafficLab.MAPA_Y
                + ConfiguracaoTrafficLab.LIMITE_PARADA;

        verificar(pixel(imagem(painel), xLesteParado + 12, yLeste) != 0x9168C9,
                "sem carros na linha inicialmente");
        avancar(passo, 60);
        verificar(pixel(imagem(painel), xLesteParado + 12, yLeste) == 0x9168C9,
                "carro leste espera durante o vermelho");
        avancar(passo, 9); // até o passo 69, todos vermelhos
        verificar(pixel(imagem(painel), xLesteParado + 12, yLeste) == 0x9168C9,
                "leste continua esperando antes do verde");
        avancar(passo, 1); // 70: L/O verde
        verificar(pixel(imagem(painel), xLesteParado + 12, yLeste) != 0x9168C9,
                "leste saiu da posição antiga após abrir o verde");
        verificar(pixel(imagem(painel), xLesteParado - 6 + 10, yLeste) == 0x9168C9,
                "leste aparece seis unidades adiante");
        avancar(passo, 15); // 85: N/S em vermelho e segundo carro norte na linha
        verificar(pixel(imagem(painel), xNorte, yNorteParado - 12) == 0x3E97D2,
                "norte aguarda a abertura");
        avancar(passo, 54); // 139: N/S ainda em vermelho
        verificar(pixel(imagem(painel), xNorte, yNorteParado - 12) == 0x3E97D2,
                "norte permanece parado no último intervalo vermelho");
        avancar(passo, 1); // 140: N/S verde
        verificar(pixel(imagem(painel), xNorte, yNorteParado - 12) != 0x3E97D2,
                "norte sai da posição de espera com sinal verde");
        verificar(pixel(imagem(painel), xNorte, yNorteParado + 6 + 10) == 0x3E97D2,
                "norte aparece seis unidades adiante");
        reiniciar.doClick(0);
        verificar(pixel(imagem(painel), xNorte, yNorteParado - 12) != 0x3E97D2,
                "reiniciar remove fila do norte");
        verificar(pixel(imagem(painel), xLesteParado + 12, yLeste) != 0x9168C9,
                "reiniciar remove carros do leste");

        PainelTransito aula5 = new PainelTransito(5);
        aula5.setSize(aula5.getPreferredSize());
        JPanel c5 = (JPanel) aula5.getComponent(0);
        avancar((JButton) c5.getComponent(2), 30);
        verificar(pixel(imagem(aula5), xLesteParado + 12, yLeste) != 0x9168C9,
                "CP5 mantém geração e passos próprios");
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
