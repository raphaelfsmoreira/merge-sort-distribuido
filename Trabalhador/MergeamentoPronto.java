// Trabalhador -> Coordenador: resposta ao PedidoDeMergeamento.
// Por herdar de Resultado, ja carrega o vetor intercalado.
public class MergeamentoPronto extends Resultado
{
    private static final long serialVersionUID = 1L;

    public MergeamentoPronto (int[] vetorMergeado) throws Exception
    {
        super (vetorMergeado);
    }

    public String toString ()
    {
        return "mergeamento pronto: "+super.toString();
    }
}
