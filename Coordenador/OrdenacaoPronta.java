// Trabalhador -> Coordenador: resposta ao PedidoDeOrdenacao.
// Por herdar de Resultado, ja carrega o vetor ordenado.
public class OrdenacaoPronta extends Resultado
{
    private static final long serialVersionUID = 1L;

    public OrdenacaoPronta (int[] vetorOrdenado) throws Exception
    {
        super (vetorOrdenado);
    }

    public String toString ()
    {
        return "ordenacao pronta: "+super.toString();
    }
}
