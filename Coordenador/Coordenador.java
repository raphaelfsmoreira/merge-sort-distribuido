import java.io.*;
import java.net.*;
import java.util.*;

// Cliente do merge sort distribuido.
// Uso: java Coordenador host:porta [host:porta ...]
//
// 1. Conecta a cada Trabalhador e pergunta sua capacidade (threads).
// 2. Pergunta ao usuario o tamanho do vetor e como preenche-lo.
// 3. Divide o vetor em partes proporcionais a capacidade de cada Trabalhador.
// 4. Envia as partes em paralelo (uma ConversaComTrabalhador por Trabalhador).
// 5. Pede aos Trabalhadores, em rodadas, o mergeamento das partes ordenadas.
// 6. Mostra o menu de resultados; ao sair, envia PedidoParaSair a todos.
public class Coordenador
{
    public static void main (String[] args)
    {
        if (args.length<1)
        {
            System.err.println ("Uso esperado: java Coordenador host:porta [host:porta ...]");
            System.err.println ("Exemplo:      java Coordenador 192.168.0.10:3001 192.168.0.11:3001\n");
            return;
        }

        // ============================================================
        // 1. CONECTAR E PERGUNTAR A CAPACIDADE DE CADA TRABALHADOR
        // ============================================================

        ArrayList<Parceiro> trabalhadores = new ArrayList<Parceiro> ();
        ArrayList<String>   nomes         = new ArrayList<String>   ();
        ArrayList<Integer>  capacidades   = new ArrayList<Integer>  ();

        for (String endereco : args)
        {
            try
            {
                String[] hostEPorta = endereco.split(":");

                Socket conexao = new Socket (hostEPorta[0],
                                             Integer.parseInt(hostEPorta[1]));

                ObjectOutputStream transmissor =
                new ObjectOutputStream (conexao.getOutputStream());

                ObjectInputStream receptor =
                new ObjectInputStream (conexao.getInputStream());

                Parceiro trabalhador =
                new Parceiro (conexao, receptor, transmissor);

                trabalhador.receba (new PedidoDeCapacidade ());
                Comunicado resposta = trabalhador.envie ();

                if (!(resposta instanceof Capacidade))
                    throw new Exception ("Resposta inesperada");

                int threads = ((Capacidade)resposta).getQuantidadeThreads();

                trabalhadores.add (trabalhador);
                nomes        .add (endereco);
                capacidades  .add (threads);

                System.out.println ("Conectado a "+endereco+" ("+threads+" thread(s))");
            }
            catch (Exception erro)
            {
                System.err.println ("Nao foi possivel usar o trabalhador "+endereco+"; ele sera ignorado.");
            }
        }

        if (trabalhadores.isEmpty())
        {
            System.err.println ("\nNenhum trabalhador disponivel!\n");
            return;
        }

        // ============================================================
        // 2 a 6. ORDENAR VETORES ATE O USUARIO ESCOLHER SAIR
        // ============================================================

        boolean continuar = true;
        while (continuar)
        {
            int[] vetorEntrada = Console.telaInicial();

            System.out.println ("\nIniciando ordenacao distribuida...");
            long inicioDistribuido = System.nanoTime();

            int[] resultado;
            try
            {
                int[][] partes = dividirProporcionalmente (vetorEntrada, capacidades);
                partes   = ordenarPartes  (partes, trabalhadores, nomes);
                resultado = mergearPartes (partes, trabalhadores, nomes);
            }
            catch (Exception erro)
            {
                System.err.println ("\n"+erro.getMessage()+" A ordenacao foi interrompida.");
                break;
            }

            long fimDistribuido = System.nanoTime();
            System.out.println ("\nOrdenacao distribuida concluida!");

            continuar = Console.telaDeResultado (
                vetorEntrada,
                resultado,
                (fimDistribuido-inicioDistribuido)/1_000_000.0);
        }

        // Libera os trabalhadores para atender outros Coordenadores
        for (Parceiro trabalhador : trabalhadores)
        {
            try
            {
                trabalhador.receba (new PedidoParaSair ());
                trabalhador.adeus  ();
            }
            catch (Exception erro)
            {} // o trabalhador ja pode ter caido; seguimos encerrando
        }

        System.out.println ("\nConexoes encerradas. Ate mais!");
    }

    // Divide o vetor em uma parte por trabalhador, com tamanho
    // proporcional a capacidade (threads) de cada um.
    // Ex.: 1000 elementos, capacidades 4, 8 e 4 (total 16) -> 250, 500, 250.
    // O ultimo trabalhador leva o que sobrar dos arredondamentos.
    private static int[][] dividirProporcionalmente
    (int[] vetor, ArrayList<Integer> capacidades)
    {
        int quantos = capacidades.size();

        long total = 0;
        for (int capacidade : capacidades)
            total += capacidade;

        int[][] partes = new int[quantos][];
        int inicio = 0;

        for (int i=0; i<quantos; i++)
        {
            // long evita estouro em vetor.length * capacidade
            int tamanho = (i==quantos-1)
                        ? vetor.length - inicio
                        : (int)((long)vetor.length * capacidades.get(i) / total);

            partes[i] = Arrays.copyOfRange (vetor, inicio, inicio+tamanho);
            inicio += tamanho;

            System.out.println ("Parte "+(i+1)+": "+tamanho+" elemento(s)");
        }

        return partes;
    }

    // Envia cada parte ao seu trabalhador ao mesmo tempo e espera
    // todos terminarem com join (mesma ideia das ThreadOrdenadoras).
    private static int[][] ordenarPartes
    (int[][] partes, ArrayList<Parceiro> trabalhadores, ArrayList<String> nomes)
    throws Exception
    {
        ConversaComTrabalhador[] conversas =
        new ConversaComTrabalhador[partes.length];

        for (int i=0; i<partes.length; i++)
        {
            conversas[i] = new ConversaComTrabalhador (
                trabalhadores.get(i), nomes.get(i),
                new PedidoDeOrdenacao (partes[i]));
            conversas[i].start();
        }

        int[][] ordenadas = new int[partes.length][];
        for (int i=0; i<partes.length; i++)
        {
            conversas[i].join();

            if (!conversas[i].deuCerto())
                throw new Exception ("O trabalhador "+nomes.get(i)+" falhou ao ordenar.");

            ordenadas[i] = conversas[i].getResultado();
        }

        return ordenadas;
    }

    // Junta as partes ordenadas em rodadas, como as ThreadMisturadoras
    // da atividade 1, mas cada par e intercalado por um trabalhador:
    // o par 0 vai para o trabalhador 0, o par 1 para o trabalhador 1...
    // Como ha no maximo (partes/2) pares por rodada e partes == trabalhadores,
    // cada trabalhador recebe no maximo um pedido por rodada.
    private static int[] mergearPartes
    (int[][] partes, ArrayList<Parceiro> trabalhadores, ArrayList<String> nomes)
    throws Exception
    {
        while (partes.length > 1)
        {
            int pares  = partes.length / 2;
            int sobra  = partes.length % 2;

            ConversaComTrabalhador[] conversas = new ConversaComTrabalhador[pares];

            for (int i=0; i<pares; i++)
            {
                conversas[i] = new ConversaComTrabalhador (
                    trabalhadores.get(i), nomes.get(i),
                    new PedidoDeMergeamento (partes[2*i], partes[2*i+1]));
                conversas[i].start();
            }

            int[][] proximas = new int[pares+sobra][];
            for (int i=0; i<pares; i++)
            {
                conversas[i].join();

                if (!conversas[i].deuCerto())
                    throw new Exception ("O trabalhador "+nomes.get(i)+" falhou ao mergear.");

                proximas[i] = conversas[i].getResultado();
            }

            // Parte sem par passa direto para a proxima rodada
            if (sobra==1)
                proximas[pares] = partes[partes.length-1];

            partes = proximas;
        }

        return partes[0];
    }
}
