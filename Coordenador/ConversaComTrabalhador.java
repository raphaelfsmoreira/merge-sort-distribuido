// Uma thread por pedido em andamento: envia UM pedido (ordenacao ou
// mergeamento) a UM trabalhador e espera o Resultado.
// Varias dessas threads rodam ao mesmo tempo, cada uma com um
// trabalhador diferente, e o Coordenador espera todas com join().
//
// Diferente do modelo do professor, a thread NAO abre a conexao:
// o Coordenador ja conectou e perguntou a capacidade antes, e a
// conexao continua aberta ate o PedidoParaSair.
public class ConversaComTrabalhador extends Thread
{
    private Parceiro   trabalhador;
    private String     nome;
    private Comunicado pedido;

    private int[]   resultado = null;
    private boolean deuCerto  = false;

    public ConversaComTrabalhador
    (Parceiro trabalhador, String nome, Comunicado pedido)
    throws Exception
    {
        if (trabalhador==null)
            throw new Exception ("Trabalhador ausente");

        if (pedido==null)
            throw new Exception ("Pedido ausente");

        this.trabalhador = trabalhador;
        this.nome        = nome;
        this.pedido      = pedido;
    }

    public void run ()
    {
        try
        {
            System.out.println ("Enviando para "+this.nome+" -> "+this.pedido);

            this.trabalhador.receba (this.pedido);

            Comunicado resposta = this.trabalhador.envie ();

            // OrdenacaoPronta e MergeamentoPronto herdam de Resultado,
            // entao um unico instanceof cobre as duas respostas.
            if (resposta instanceof Resultado)
            {
                this.resultado = ((Resultado)resposta).getVetorResultante();
                this.deuCerto  = true;
                System.out.println ("Recebido de "+this.nome+" <- "+resposta);
            }
        }
        catch (Exception erro)
        {
            System.err.println ("Falha com o trabalhador "+this.nome);
        }
    }

    public boolean deuCerto ()
    {
        return this.deuCerto;
    }

    public int[] getResultado ()
    {
        return this.resultado;
    }
}
