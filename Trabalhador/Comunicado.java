import java.io.*;

// Classe mae de toda mensagem que trafega entre Coordenador e Trabalhador.
// Serializable permite que o ObjectOutputStream transforme o objeto em bytes.
// O serialVersionUID precisa ser igual nas copias das duas pastas.
public class Comunicado implements Serializable, Cloneable
{
    private static final long serialVersionUID = 1L;
}
