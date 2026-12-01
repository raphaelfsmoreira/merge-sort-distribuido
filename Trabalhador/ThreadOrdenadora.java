

public class ThreadOrdenadora extends Thread{

    // Vetor de entrada
    private final int[] vetor;
    // Vetor de saida apos passar pela ordenacao
    private int[] resultado;

    public ThreadOrdenadora(int[] vetor){
        this.vetor = vetor;
    }

    // Cada thread recebera uma particao do vetor e executara o metodo de ordenacao do Merge Sort
    @Override
    public void run(){
        resultado = MergeSort.ordenar(vetor);
    }

    public int[] getResultado(){
        return resultado;
    }

}
