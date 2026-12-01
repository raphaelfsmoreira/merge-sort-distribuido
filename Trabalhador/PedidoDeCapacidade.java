// Coordenador -> Trabalhador: "quantas threads voce usa para ordenar?"
// Nao carrega dados; o tipo da mensagem ja e a pergunta.
public class PedidoDeCapacidade extends Comunicado
{
    private static final long serialVersionUID = 1L;

    public String toString ()
    {
        return "pedido de capacidade";
    }
}
