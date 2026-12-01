import java.io.*;

// Servidor do merge sort distribuido.
// Uso: java Trabalhador [PORTA]
//
// A main inicia a AceitadoraDeConexao (que atende um Coordenador por vez)
// e fica esperando o comando DESATIVAR no teclado para encerrar o servidor.
public class Trabalhador
{
    public static String PORTA_PADRAO = "3001";

    public static void main (String[] args)
    {
        if (args.length>1)
        {
            System.err.println ("Uso esperado: java Trabalhador [PORTA]\n");
            return;
        }

        String porta=Trabalhador.PORTA_PADRAO;

        if (args.length==1)
            porta = args[0];

        AceitadoraDeConexao aceitadoraDeConexao=null;
        try
        {
            aceitadoraDeConexao = new AceitadoraDeConexao (porta);
            aceitadoraDeConexao.start();
        }
        catch (Exception erro)
        {
            System.err.println ("Escolha uma porta apropriada e liberada para uso!\n");
            return;
        }

        System.out.println ("Trabalhador ativo na porta "+porta+"!");
        System.out.println ("Threads ordenadoras: "+Trabalhador.getQuantidadeThreads());
        System.out.println ("Digite DESATIVAR para encerrar.\n");

        BufferedReader teclado =
        new BufferedReader (new InputStreamReader (System.in));

        for(;;)
        {
            String comando=null;
            try
            {
                comando = teclado.readLine();
            }
            catch (Exception erro)
            {}

            if (comando==null) // fim da entrada (ex.: Ctrl+D)
                break;

            if (comando.trim().equalsIgnoreCase("DESATIVAR"))
                break;

            System.err.println ("Comando invalido! Digite DESATIVAR para encerrar.");
        }

        System.out.println ("Trabalhador desativado.");
        // A AceitadoraDeConexao fica bloqueada no accept() esperando o proximo
        // Coordenador; System.exit encerra o processo inteiro, com todas as threads.
        System.exit (0);
    }

    // Quantas threads ordenadoras este trabalhador usa de fato:
    // processadores - 1, no minimo 1 (mesma regra da atividade 1).
    // E esse numero que vai na mensagem Capacidade.
    public static int getQuantidadeThreads ()
    {
        return Math.max (1, Runtime.getRuntime().availableProcessors()-1);
    }
}
