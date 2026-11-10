import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Infraestrutura fornecida: inicia na Aula 3, sem respostas de exercícios. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        int aula = 3;
        if (args.length > 0) {
            if ("--aula3".equals(args[0])) aula = 3;
            else if ("--aula4".equals(args[0])) aula = 4;
            else if ("--aula5".equals(args[0])) aula = 5;
            else if ("--aula6".equals(args[0])) aula = 6;
            else {
                System.err.println("Modo inválido. Use --aula3, --aula4, --aula5 ou --aula6.");
                return;
            }
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("A janela requer um ambiente gráfico. Use sh testar.sh para o teste sem janela.");
            return;
        }
        final int aulaSelecionada = aula;
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("TrafficLab — atividade do aluno");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setContentPane(new PainelTransito(aulaSelecionada));
            janela.pack();
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
