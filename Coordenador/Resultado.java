// Trabalhador -> Coordenador: o vetor resultante de uma operacao.
// No somador do professor guardava um long; aqui guarda o vetor.
// Nao e enviado diretamente: o Trabalhador envia uma das subclasses
// (OrdenacaoPronta ou MergeamentoPronto), que dizem QUAL operacao terminou.
public class Resultado extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int[] vetorResultante;

    public Resultado (int[] vetorResultante) throws Exception
    {
        if (vetorResultante==null)
            throw new Exception ("Vetor resultante ausente");

        this.vetorResultante = vetorResultante;
    }

    public int[] getVetorResultante ()
    {
        return this.vetorResultante;
    }

    public String toString ()
    {
        return "resultado com "+this.vetorResultante.length+" elemento(s)";
    }
}
