
import java.util.Scanner;

public final class Teclado{

    private static final Scanner SCANNER = new Scanner(System.in);

    // Classe de metodos estaticos. Nao precisa de construtor publico...
    private Teclado() {}

    public static void aguardarTecla() {
        System.out.println("\nPressione ENTER para voltar ao menu...");
        SCANNER.nextLine();
    }

    // Metodo para leitura de int com as validacoes (valor minimo e maximo permitidos)
    public static int lerInteiro(int minimoValido, int maximoValido) {

        // Excecao para tempo de compilacao
        if (minimoValido > maximoValido) {
            throw new IllegalArgumentException(
                    "O minimo nao pode ser maior que o maximo."
            );
        }

        while (true) {
            String input = SCANNER.nextLine().trim();

            try {
                int valor = Integer.parseInt(input);

                if (valor >= minimoValido && valor <= maximoValido) {
                    return valor;
                }

                System.out.println(
                        "Por favor, insira um numero de "
                                + minimoValido + " a " + maximoValido + "."
                );

                // Captura a excecao de erro de parsing nao possivel (usuario insere um char, por exemplo).
            } catch (NumberFormatException e) {
                System.out.println("Por favor, insira um numero inteiro valido.");
            }
        }
    }

    // Sobrecarga para sem intervalo de validacao (implicitamente seria o menor e maior valor de int
    // para a linguagem...

    public static int lerInteiro(){
        return lerInteiro(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    // Sobrecarga do metodo para exibicao de cabecalho com mensagem
    public static int lerInteiro(
            String mensagem,
            int minimoValido,
            int maximoValido
    ) {
        System.out.println(mensagem);

        return lerInteiro(minimoValido, maximoValido);
    }
}
