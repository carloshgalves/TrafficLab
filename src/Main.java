import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Inicializa a janela; as regras de trânsito não pertencem a esta classe. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Este programa precisa de ambiente gráfico. Para o teste sem janela, execute SmokeTest.");
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("TrafficLab — cruzamento");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setContentPane(new PainelTransito(args.length > 0 && "--aula3".equals(args[0])));
            janela.pack();
            // A interface desta sequência tem dimensões fixas para o laboratório.
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
