// Trabalhador -> Coordenador: resposta ao PedidoDeCapacidade.
// Leva o numero de threads ordenadoras que o trabalhador de fato usa
// (processadores - 1, no minimo 1). O Coordenador usa esse numero
// para dividir o vetor proporcionalmente entre os trabalhadores.
public class Capacidade extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int quantidadeThreads;

    public Capacidade (int quantidadeThreads) throws Exception
    {
        if (quantidadeThreads<1)
            throw new Exception ("Quantidade de threads invalida");

        this.quantidadeThreads = quantidadeThreads;
    }

    public int getQuantidadeThreads ()
    {
        return this.quantidadeThreads;
    }

    public String toString ()
    {
        return "capacidade de "+this.quantidadeThreads+" thread(s)";
    }
}
