// Classe que faz toda a logica de dividir o vetor e coordenar as threads de ordenacao e intercalacao do mergesort.

// O fluxo logico e o seguinte:
// 0. Obter o numero de threads que existirao com base nos processadores disponiveis (metodo obterQuantidadeThreads()).
// 1. Particionamento do vetor de acordo com o numero de threads (metodo particionarVetor()).
// 2. Criar as threads ordenadoras (metodo OrdenarParticoes()).
// 3. Inicia as threads
// 4. Aguarda cada uma com join().
// 5. Criar e executar as threads misturadoras (metodo
// 6. Retornar o vetor ordenado


import java.util.Arrays;

public class Coordenadora {

    private Coordenadora(){}

    public static int obterQuantidadeThreads(int tamanhoVetor){
        // Obtem a quantidade de processadores disponiveis
        int processadoresDisponiveis = Runtime.getRuntime().availableProcessors();

        // A quantidade de threads sera, no minimo 1 ou no maximo o numero de elementos do vetor
        // Nao ha razao para ter mais threads do que numero de elementos...
        int quantidadeThreads = Math.max(
                1,
                Math.min(processadoresDisponiveis - 1, tamanhoVetor)
        );

        System.out.println("Processadores disponiveis = " + processadoresDisponiveis);
        System.out.println("Numero de threads = "+ quantidadeThreads);

        return quantidadeThreads;
    }

    public static int[][] particionarVetor(int[] vetor, int quantidadeParticoes){

        // Lembrando que a quantidade de particoes do vetor sera a quantidade de threads calculada.

        int[][] particoes = new int[quantidadeParticoes][];

        int tamanhoBase = vetor.length / quantidadeParticoes;
        int resto = vetor.length % quantidadeParticoes;

        // Para o caso de divisoes nao exatas do vetor
        // Por exemplo: 11 elementos para 3 threads.
        // 11 / 3 = 3 particoes
        // 11 % 3 = 2 resto.
        // Logo, o tamanho inicial planejado seria de 3 particoes de tamanho 3, mas sobrariam 2 elementos sem estar em
        // particoes.
        // A ideia e redistribuir os elementos que sobraram nas primeiras (n-1) particoes. Desse modo,
        // sempre ha n-1 particoes de tamanho ()
        // Para o exemplo, entao, teriamos 2 particoes de 4 elementos e 1 particao de 3 elementos (4+4+3 = 11).

        int inicio = 0;

        for (int i = 0; i < quantidadeParticoes; i++) {

            // O tamanho do array ira aumentar em 1 para as (n-1) particoes.
            int tamanho = tamanhoBase + (i < resto ? 1 : 0);

            particoes[i] = Arrays.copyOfRange(
                    vetor, inicio, inicio + tamanho
            );

            // A proxima iteracao inicia no indice do tamanho da particao anterior...
            inicio += tamanho;
        }

        return particoes;
    }

    public static int[][] ordenarParticoes(int[][] particoes) throws InterruptedException{

        // A quantidade de particoes e estritamente igual ao numero de threads definido...
        ThreadOrdenadora[] ordenadoras = new ThreadOrdenadora[particoes.length];

        // Cada thread e instanciada e recebe sua respectiva particao...

        for(int i = 0; i < particoes.length; i++){

            ordenadoras[i] = new ThreadOrdenadora(particoes[i]);

            ordenadoras[i].start();
            System.out.println("Iniciando thread ordenadora " + (i+1));
        }

        // Aguarda as threads ordenadoras

        for(int i = 0; i < particoes.length; i++){

            ordenadoras[i].join();

            // Cada particao recebe sua ordenada respectiva
            particoes[i] = ordenadoras[i].getResultado();

        }

        return particoes;
    }

    public static int[] misturarParticoes(int[][] particoes) throws InterruptedException{

        while(particoes.length > 1){

            // Define quantos pares de intercalacao havera, e se havera uma particao sem par
            int pares = particoes.length / 2;
            int restoParticoes = particoes.length % 2;

            // Aqui havera
            ThreadMisturadora misturadoras[] = new ThreadMisturadora[pares];

            // A matriz armazena o indice das particoes que participarao da proxima rodada
            int[][] proximasParticoes = new int[pares + restoParticoes][];

            // Criando e iniciando as misturadoras

            for(int i = 0; i < pares; i++){

                // Lembrando que o metodo do merge de intercalar recebe duas particoes.
                // No caso, recebera duas particoes adjacentes (0,1), (1,2), etc.
                misturadoras[i] = new ThreadMisturadora(
                        particoes[2*i],
                        particoes[2*i + 1]
                );

                misturadoras[i].start();

            }

            // Aguarda a conclusao de cada rodada
            for(int i = 0; i < pares; i++){

                misturadoras[i].join();

                proximasParticoes[i] = misturadoras[i].getResultado();
            }

            // Carrega a particao sem par caso haja uma

            if(restoParticoes == 1){

                proximasParticoes[pares] = particoes[particoes.length - 1];

            }

            particoes = proximasParticoes;
        }

        return particoes[0];

    }

    // Junta os passos acima num unico metodo, para a SupervisoraDeConexao
    // ordenar o pedaco recebido do Coordenador exatamente como a atividade 1 fazia.
    public static int[] ordenarEmParalelo(int[] vetor) throws InterruptedException{

        int quantidadeThreads = obterQuantidadeThreads(vetor.length);

        int[][] particoes = particionarVetor(vetor, quantidadeThreads);

        particoes = ordenarParticoes(particoes);

        return misturarParticoes(particoes);
    }

}
