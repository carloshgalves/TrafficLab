import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Infraestrutura FORNECIDA: cria, atualiza e remove objetos Veiculo.
 * A lista e o agendamento não são exercícios para os alunos.
 */
public final class CenarioVeiculos {
    private static final int VELOCIDADE_PADRAO = 6;
    private static final int POSICAO_INICIAL = 16;
    private static final int INTERVALO_GERACAO = 24;
    private static final int DISTANCIA_MINIMA_NA_ENTRADA = 40;
    private static final int LIMITE_VEICULOS = 24;

    private final List<Veiculo> veiculos = new ArrayList<>();
    private int passos;

    /** Um passo do motor: gera um par alternado e move os veículos existentes. */
    public void atualizar() {
        passos++;
        if ((passos - 1) % INTERVALO_GERACAO == 0) {
            boolean eixoNorteSul = ((passos - 1) / INTERVALO_GERACAO) % 2 == 0;
            if (eixoNorteSul) {
                adicionarSeHouverEspaco(Direcao.NORTE);
                adicionarSeHouverEspaco(Direcao.SUL);
            } else {
                adicionarSeHouverEspaco(Direcao.LESTE);
                adicionarSeHouverEspaco(Direcao.OESTE);
            }
        }

        Iterator<Veiculo> iterador = veiculos.iterator();
        while (iterador.hasNext()) {
            Veiculo veiculo = iterador.next();
            if (!haVeiculoProximoAFrente(veiculo)) {
                veiculo.mover();
            }
            if (veiculo.getPosicao() > ConfiguracaoTrafficLab.MAPA_TAMANHO + 20) {
                iterador.remove();
            }
        }
    }

    /** Evita que um carro da mesma faixa alcance outro que parou. */
    private boolean haVeiculoProximoAFrente(Veiculo veiculo) {
        for (Veiculo outro : veiculos) {
            if (outro != veiculo && outro.getDirecao() == veiculo.getDirecao()
                    && outro.getPosicao() > veiculo.getPosicao()
                    && outro.getPosicao() - veiculo.getPosicao() - veiculo.getVelocidade()
                    < DISTANCIA_MINIMA_NA_ENTRADA) {
                return true;
            }
        }
        return false;
    }

    private void adicionarSeHouverEspaco(Direcao direcao) {
        if (veiculos.size() >= LIMITE_VEICULOS) {
            return;
        }
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getDirecao() == direcao
                    && veiculo.getPosicao() < POSICAO_INICIAL + DISTANCIA_MINIMA_NA_ENTRADA) {
                return;
            }
        }
        veiculos.add(new Veiculo(direcao, POSICAO_INICIAL, VELOCIDADE_PADRAO));
    }

    public void reiniciar() {
        veiculos.clear();
        passos = 0;
    }

    /** Consulta para a interface; não permite adicionar ou remover objetos pela lista. */
    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }
}
