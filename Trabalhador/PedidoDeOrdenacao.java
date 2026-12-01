// Coordenador -> Trabalhador: "ordene este pedaco do vetor".
// O Trabalhador ordena em paralelo (como na atividade 1)
// e responde com uma OrdenacaoPronta.
public class PedidoDeOrdenacao extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int[] vetor;

    public PedidoDeOrdenacao (int[] vetor) throws Exception
    {
        if (vetor==null)
            throw new Exception ("Vetor ausente");

        this.vetor = vetor;
    }

    public int[] getVetor ()
    {
        return this.vetor;
    }

    public String toString ()
    {
        return "ordenacao de "+this.vetor.length+" elemento(s)";
    }
}
