
import java.util.Arrays;


// Classe com metodos estaticos para exibicao de interface
public final class Console{

    private Console() {}

    // Metodo que imprime a tela inicial do programa
    // Ele retorna o vetor de entrada inputado pelo usuario

    public static int[] telaInicial(){

        System.out.println("""
        ========================================================
                   ORDENACAO DISTRIBUIDA DE VETORES
        ========================================================
                      PUC-Campinas
                  Engenharia de Software

       Merge Sort distribuido entre varios servidores
        --------------------------------------------------------
          1. Defina o tamanho e os valores do vetor.
          2. Aguarde a ordenacao distribuida.
          3. Consulte o resultado e o tempo de execucao.
        ========================================================
        """);

        System.out.println("Insira o tamanho do vetor a ser ordenado:");

        // O vetor devera ter, no minimo, um elemento.
        int tamanho = Teclado.lerInteiro(1, Integer.MAX_VALUE);

        System.out.println("Como deseja gerar os valores do vetor?");
        System.out.println("""
                [1] - Gerar manualmente
                [2] - Gerar aleatoriamente
                """);

        int opcao = Teclado.lerInteiro(1,2);

        // Os metodos de GerarVetor ja retornam um array de int que e o proprio retorno do
        // metodo corrente.
        return switch (opcao) {
            case 1 -> GeradorVetor.gerarManual(tamanho);
            case 2 -> GeradorVetor.gerarAleatorio(tamanho);
            default -> throw new IllegalStateException(
                    "Uma opcao inesperada foi recebida:" + opcao
            );
        };
    }

    // Retorna true se o usuario quer ordenar um novo vetor e false se quer sair.
    // (Na atividade 1 a opcao Sair chamava System.exit; agora o Coordenador
    // precisa avisar os servidores com PedidoParaSair antes de terminar.)
    public static boolean telaDeResultado(
            int[] vetorOriginal,
            int[] vetorOrdenado,
            double tempoExecucaoDistribuida
    ) {

        System.out.println("Vetor ordenado com sucesso!");

        while(true){

            System.out.println("Selecione a opcao:");
            System.out.println("""
                [1] - Exibir vetor original
                [2] - Exibir vetor ordenado
                [3] - Exibir tempo de execucao
                [4] - Reiniciar novo vetor
                
                [5] - Sair
                """);

            int opcao = Teclado.lerInteiro(1, 5);

            switch (opcao) {
                case 1 -> imprimirVetor(vetorOriginal);
                case 2 -> imprimirVetor(vetorOrdenado);
                case 3 -> imprimirTempoDeExecucao(tempoExecucaoDistribuida);
                case 4 -> { return true; }
                case 5 -> { return false; }
            }
        }
    }

    private static void imprimirVetor(int[] vetor){

        System.out.println("""
            //
            // EXIBICAO DO VETOR
            //
            """);

        System.out.println("Tamanho do vetor: " + vetor.length);

        System.out.println("""
            [1] - Exibir vetor completo
            [2] - Exibir os primeiros 100 elementos
            """);

        int opcao = Teclado.lerInteiro(1, 2);

        // O metodo Arrays.toString transforma o array em formato de string. Exemplo: [1, 2, 3, 4]
        switch (opcao) {
            case 1 -> {
                System.out.println(Arrays.toString(vetor));
            }

            case 2 -> {
                int limite = Math.min(100, vetor.length);

                int[] amostra = Arrays.copyOfRange(vetor, 0, limite);

                System.out.println(Arrays.toString(amostra));
            }
        }

        Teclado.aguardarTecla();
    }

    private static void imprimirTempoDeExecucao(double tempoExecucaoDistribuida){

        System.out.println("""
                //
                // PERFORMANCE DE EXECUCAO
                //
                """);

        System.out.printf("Tempo da ordenacao distribuida: %.3f ms%n",
                tempoExecucaoDistribuida);

        Teclado.aguardarTecla();
    }
}
