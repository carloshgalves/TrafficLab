/** Testes de domínio da Aula 3: simples e independentes da interface. */
public final class SemaforoTest {
    private static int verificacoes;

    private SemaforoTest() {
    }

    public static void main(String[] args) {
        testarEstadoInicialEIndependencia();
        testarTransicoes();
        testarEstadosInvalidos();
        testarDemonstracao();
        System.out.println("OK: " + verificacoes + " verificacoes de Semaforo e CP3 passaram.");
    }

    private static void testarEstadoInicialEIndependencia() {
        Semaforo norte = new Semaforo(EstadoSemaforo.VERMELHO);
        Semaforo sul = new Semaforo(EstadoSemaforo.VERDE);
        verificar(norte.getEstado() == EstadoSemaforo.VERMELHO, "construtor norte");
        verificar(sul.getEstado() == EstadoSemaforo.VERDE, "construtor sul");
        norte.setEstado(EstadoSemaforo.AMARELO);
        verificar(norte.getEstado() == EstadoSemaforo.AMARELO, "setter altera o objeto");
        verificar(sul.getEstado() == EstadoSemaforo.VERDE, "instancias independentes");
    }

    private static void testarTransicoes() {
        Semaforo semaforo = new Semaforo(EstadoSemaforo.VERDE);
        semaforo.avancar();
        verificar(semaforo.getEstado() == EstadoSemaforo.AMARELO, "verde para amarelo");
        semaforo.avancar();
        verificar(semaforo.getEstado() == EstadoSemaforo.VERMELHO, "amarelo para vermelho");
        semaforo.avancar();
        verificar(semaforo.getEstado() == EstadoSemaforo.VERDE, "vermelho para verde");
        Semaforo outro = new Semaforo(EstadoSemaforo.VERMELHO);
        outro.avancar();
        verificar(outro.getEstado() == EstadoSemaforo.VERDE, "ciclo com inicio vermelho");
    }

    private static void testarEstadosInvalidos() {
        try {
            new Semaforo(null);
            throw new AssertionError("Estado inicial nulo deve ser rejeitado");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
        Semaforo semaforo = new Semaforo(EstadoSemaforo.VERDE);
        try {
            semaforo.setEstado(null);
            throw new AssertionError("Novo estado nulo deve ser rejeitado");
        } catch (IllegalArgumentException esperado) {
            verificacoes++;
        }
        verificar(semaforo.getEstado() == EstadoSemaforo.VERDE, "setter invalido preserva estado");
    }

    private static void testarDemonstracao() {
        TesteSemaforo demo = new TesteSemaforo();
        verificar(demo.getNorte() != demo.getSul(), "norte e sul sao objetos diferentes");
        verificar(demo.getLeste() != demo.getOeste(), "leste e oeste sao objetos diferentes");
        verificar(demo.getNorte().getEstado() == EstadoSemaforo.VERDE, "norte inicia verde");
        verificar(demo.getSul().getEstado() == EstadoSemaforo.VERDE, "sul inicia verde");
        verificar(demo.getLeste().getEstado() == EstadoSemaforo.VERMELHO, "leste inicia vermelho");
        verificar(demo.getOeste().getEstado() == EstadoSemaforo.VERMELHO, "oeste inicia vermelho");
        for (int i = 0; i < 7; i++) {
            demo.atualizar();
        }
        verificar(demo.getNorte().getEstado() == EstadoSemaforo.VERDE, "sem transicao antes do oitavo passo");
        demo.atualizar();
        verificar(demo.getNorte().getEstado() == EstadoSemaforo.AMARELO, "norte muda no passo 8");
        verificar(demo.getSul().getEstado() == EstadoSemaforo.VERDE, "sul ainda verde no passo 8");
        verificar(demo.getLeste().getEstado() == EstadoSemaforo.VERMELHO, "leste ainda nao mudou");
        for (int i = 0; i < 4; i++) {
            demo.atualizar();
        }
        verificar(demo.getSul().getEstado() == EstadoSemaforo.AMARELO, "sul muda no passo 12");
        verificar(demo.getLeste().getEstado() == EstadoSemaforo.VERMELHO, "leste aguarda o passo 16");
        for (int i = 0; i < 4; i++) {
            demo.atualizar();
        }
        verificar(demo.getLeste().getEstado() == EstadoSemaforo.VERDE, "leste muda no passo 16");
        verificar(demo.getOeste().getEstado() == EstadoSemaforo.VERMELHO, "oeste ainda vermelho no passo 16");
        for (int i = 0; i < 4; i++) {
            demo.atualizar();
        }
        verificar(demo.getOeste().getEstado() == EstadoSemaforo.VERDE, "oeste muda no passo 20");
        for (int i = 0; i < 4; i++) {
            demo.atualizar();
        }
        verificar(demo.getNorte().getEstado() == EstadoSemaforo.VERDE
                && demo.getLeste().getEstado() == EstadoSemaforo.VERDE,
                "sem controlador pode surgir verde conflitante no passo 24");
        Semaforo norteAnterior = demo.getNorte();
        demo.reiniciar();
        verificar(demo.getNorte() != norteAnterior, "reiniciar recria instancias");
        verificar(demo.getNorte().getEstado() == EstadoSemaforo.VERDE, "reset restaura verde NS");
        verificar(demo.getLeste().getEstado() == EstadoSemaforo.VERMELHO, "reset restaura vermelho LO");
        demo.getNorte().setEstado(EstadoSemaforo.VERMELHO);
        verificar(demo.getSul().getEstado() == EstadoSemaforo.VERDE, "alterar um sinal nao altera o outro");
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError(descricao);
        }
        verificacoes++;
    }
}
