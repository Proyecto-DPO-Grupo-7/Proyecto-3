package clubseneca.vista.componentes;

/**
 * Elemento de un combo: un texto que ve el usuario y el objeto del modelo que
 * representa. La vista solo guarda la referencia; quien la interpreta es el controlador.
 */
public class Opcion {
    private final String texto;
    private final Object valor;

    public Opcion(String texto, Object valor) {
        this.texto = texto;
        this.valor = valor;
    }

    public String getTexto() {
        return texto;
    }

    public Object getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return texto;
    }
}
