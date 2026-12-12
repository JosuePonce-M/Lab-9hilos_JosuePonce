
package sistemalogistico.esctructuras;



    public class ListaEnlazada<T> {

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamano;

    public ListaEnlazada() {
        this.primero = null;
        this.ultimo = null;
        this.tamano = 0;
    }

  
    public void agregar(T valor) {
        Nodo<T> nuevo = new Nodo<>(valor);
        if (estaVacia()) {
            primero = nuevo;
            ultimo = nuevo;
        } else {
            ultimo.setSiguiente(nuevo);
            ultimo = nuevo;
        }
        tamano++;
    }

    
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }
        Nodo<T> actual = primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getValor();
    }

   
    public boolean buscar(T valor) {
        Nodo<T> actual = primero;
        while (actual != null) {
            if (actual.getValor().equals(valor)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

     public boolean eliminar(T valor) {
        Nodo<T> anterior = null;
        Nodo<T> actual = primero;
        while (actual != null) {
            if (actual.getValor().equals(valor)) {
                if (anterior == null) {
                    primero = actual.getSiguiente();
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                if (actual == ultimo) {
                    ultimo = anterior;
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    
    public T eliminarEn(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }
        Nodo<T> eliminado;
        if (indice == 0) {
            eliminado = primero;
            primero = primero.getSiguiente();
            if (primero == null) {
                ultimo = null;
            }
        } else {
            Nodo<T> anterior = primero;
            for (int i = 0; i < indice - 1; i++) {
                anterior = anterior.getSiguiente();
            }
            eliminado = anterior.getSiguiente();
            anterior.setSiguiente(eliminado.getSiguiente());
            if (eliminado == ultimo) {
                ultimo = anterior;
            }
        }
        tamano--;
        return eliminado.getValor();
    }

   
    public String recorrerLi() {
        String texto = "";
        Nodo<T> actual = primero;
        while (actual != null) {
            texto = texto + actual.getValor().toString() + "\n";
            actual = actual.getSiguiente();
        }
        return texto;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    
    public void limpiar() {
        primero = null;
        ultimo = null;
        tamano = 0;
    }
}

