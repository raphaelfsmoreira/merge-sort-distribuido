import java.io.*;
import java.net.*;

// Conversa com UM Coordenador: le cada Comunicado que chega e responde.
//   PedidoDeCapacidade  -> Capacidade (threads usadas para ordenar)
//   PedidoDeOrdenacao   -> OrdenacaoPronta (vetor ordenado em paralelo)
//   PedidoDeMergeamento -> MergeamentoPronto (os dois vetores intercalados)
//   PedidoParaSair      -> encerra a conversa
public class SupervisoraDeConexao extends Thread
{
    private Parceiro coordenador;
    private Socket   conexao;

    public SupervisoraDeConexao (Socket conexao) throws Exception
    {
        if (conexao==null)
            throw new Exception ("Conexao ausente");

        this.conexao = conexao;
    }

    public void run ()
    {
        ObjectOutputStream transmissor;
        try
        {
            transmissor =
            new ObjectOutputStream(
            this.conexao.getOutputStream());
        }
        catch (Exception erro)
        {
            return;
        }

        ObjectInputStream receptor=null;
        try
        {
            receptor=
            new ObjectInputStream(
            this.conexao.getInputStream());
        }
        catch (Exception err0)
        {
            try
            {
                transmissor.close();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }

        try
        {
            this.coordenador =
            new Parceiro (this.conexao,
                          receptor,
                          transmissor);
        }
        catch (Exception erro)
        {} // sei que passei os parametros corretos

        try
        {
            for(;;)
            {
                Comunicado comunicado = this.coordenador.envie ();

                if (comunicado==null)
                    return;
                else if (comunicado instanceof PedidoDeCapacidade)
                {
                    System.out.println ("Recebi: "+comunicado);

                    this.coordenador.receba (
                    new Capacidade (Trabalhador.getQuantidadeThreads()));
                }
                else if (comunicado instanceof PedidoDeOrdenacao)
                {
                    PedidoDeOrdenacao pedido = (PedidoDeOrdenacao)comunicado;
                    System.out.println ("Recebi: "+pedido);

                    long inicio = System.nanoTime();
                    int[] ordenado =
                    Coordenadora.ordenarEmParalelo (pedido.getVetor());
                    long fim = System.nanoTime();

                    System.out.println ("Ordenacao concluida em "+(fim-inicio)/1_000_000.0+" ms");

                    this.coordenador.receba (new OrdenacaoPronta (ordenado));
                }
                else if (comunicado instanceof PedidoDeMergeamento)
                {
                    PedidoDeMergeamento pedido = (PedidoDeMergeamento)comunicado;
                    System.out.println ("Recebi: "+pedido);

                    int[] mergeado =
                    MergeSort.intercalar (pedido.getPrimeiro(),
                                          pedido.getSegundo());

                    this.coordenador.receba (new MergeamentoPronto (mergeado));
                }
                else if (comunicado instanceof PedidoParaSair)
                {
                    System.out.println ("Recebi: pedido para sair");
                    this.coordenador.adeus();
                    return;
                }
            }
        }
        catch (Exception erro)
        {
            System.err.println ("Conexao com o Coordenador perdida.");
            try
            {
                transmissor.close ();
                receptor   .close ();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }
    }
}
