import java.net.*;

// Fica esperando Coordenadores se conectarem na porta do Trabalhador.
// Diferente do modelo do professor, atende UM Coordenador por vez:
// inicia a SupervisoraDeConexao e espera ela terminar (join) antes
// de aceitar a proxima conexao.
public class AceitadoraDeConexao extends Thread
{
    private ServerSocket pedido;

    public AceitadoraDeConexao (String porta) throws Exception
    {
        if (porta==null)
            throw new Exception ("Porta ausente");

        try
        {
            this.pedido =
            new ServerSocket (Integer.parseInt(porta));
        }
        catch (Exception  erro)
        {
            throw new Exception ("Porta invalida");
        }
    }

    public void run ()
    {
        for(;;)
        {
            Socket conexao=null;
            try
            {
                conexao = this.pedido.accept();
            }
            catch (Exception erro)
            {
                continue;
            }

            System.out.println ("Coordenador conectado: "+conexao.getInetAddress().getHostAddress());

            SupervisoraDeConexao supervisoraDeConexao=null;
            try
            {
                supervisoraDeConexao =
                new SupervisoraDeConexao (conexao);
            }
            catch (Exception erro)
            {} // sei que passei parametros corretos para o construtor

            supervisoraDeConexao.start();

            // Espera o Coordenador atual terminar (PedidoParaSair ou queda
            // da conexao) antes de voltar ao accept() e atender o proximo.
            try
            {
                supervisoraDeConexao.join();
            }
            catch (InterruptedException erro)
            {}

            System.out.println ("Coordenador desconectado. Aguardando o proximo...\n");
        }
    }
}
