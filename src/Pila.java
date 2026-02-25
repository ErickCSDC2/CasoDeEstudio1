/**
 * Implementación genérica de una pila (LIFO) utilizando lista enlazada.
 *
 * @param <T> tipo de dato almacenado
 */
public class Pila<T> {
    private Nodo<T> cima;
    private int tamanio;

    public Pila() {
        this.cima = null;
        this.tamanio = 0;
    }

    /**
     * Inserta un elemento en la cima de la pila.
     */
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    /**
     * Extrae y devuelve el elemento de la cima.
     * @throws IllegalStateException si la pila está vacía
     */
    public T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede desapilar: la pila está vacía.");
        }

        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    /**
     * Devuelve el elemento de la cima sin extraerlo.
     * @throws IllegalStateException si la pila está vacía
     */
    public T cima() {
        if (estaVacia()) {
            throw new IllegalStateException("No se puede consultar la cima: la pila está vacía.");
        }
        return cima.getDato();
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public void limpiar() {
        cima = null;
        tamanio = 0;
    }

    /**
     * Representación textual de la pila desde la cima hacia abajo.
     */
    @Override
    public String toString() {
        if (estaVacia()) {
            return "[vacía]";
        }

        StringBuilder sb = new StringBuilder();
        Nodo<T> actual = cima;
        sb.append("CIMA -> ");
        while (actual != null) {
            sb.append("[").append(actual.getDato()).append("]");
            if (actual.getSiguiente() != null) {
                sb.append(" -> ");
            }
            actual = actual.getSiguiente();
        }
        return sb.toString();
    }
}