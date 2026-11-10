/** Parâmetros visuais fixos fornecidos pelo material didático. */
public final class ConfiguracaoTrafficLab {
    public static final int LARGURA_JANELA = 920;
    public static final int ALTURA_JANELA = 620;
    public static final int MAPA_X = 24;
    public static final int MAPA_Y = 32;
    public static final int MAPA_TAMANHO = 540;
    public static final int LARGURA_VIA = 112;
    /** Centro máximo do carro antes da linha de parada (inclui metade do comprimento). */
    public static final int LIMITE_PARADA = MAPA_TAMANHO / 2 - LARGURA_VIA / 2 - 17 - 14 - 1;

    private ConfiguracaoTrafficLab() {
        // Não há instâncias desta classe de constantes.
    }
}
