
package sistemalogistico.estructuras;


import sistemalogistico.modelo.Paquete;

public class ZonaLogistica {

    private String nombre;
    private int capacidad;
    private ListaEnlazada<Paquete> paquetes;

    public ZonaLogistica(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.paquetes = new ListaEnlazada<>();
    }

    
    public synchronized void poner(Paquete p) throws InterruptedException {
        while (paquetes.tamano() >= capacidad) {
            wait();
        }
        paquetes.agregar(p);
        notifyAll();
    }

    
    public synchronized Paquete sacar() throws InterruptedException {
        while (paquetes.estaVacia()) {
            wait();
        }
        int indiceMejor = buscarIndicePrioritario();
        Paquete p = paquetes.eliminarEn(indiceMejor);
        notifyAll();
        return p;
    }

  
    private int buscarIndicePrioritario() {
        int indiceMejor = 0;
        int mejorNivel = paquetes.obtener(0).getPrioridad().getNivel();
        for (int i = 1; i < paquetes.tamano(); i++) {
            int nivel = paquetes.obtener(i).getPrioridad().getNivel();
            if (nivel < mejorNivel) {
                mejorNivel = nivel;
                indiceMejor = i;
            }
        }
        return indiceMejor;
    }
    
    public synchronized Paquete sacarDeRuta(String ruta) throws InterruptedException {
        int indice = buscarIndiceDeRuta(ruta);
        while (indice == -1) {
            wait();
            indice = buscarIndiceDeRuta(ruta);
        }
        Paquete p = paquetes.eliminarEn(indice);
        notifyAll();
        return p;
    }

    
    private int buscarIndiceDeRuta(String ruta) {
        int indiceMejor = -1;
        int mejorNivel = 99;
        for (int i = 0; i < paquetes.tamano(); i++) {
            Paquete p = paquetes.obtener(i);
            if (p.getRuta().equals(ruta) && p.getPrioridad().getNivel() < mejorNivel) {
                mejorNivel = p.getPrioridad().getNivel();
                indiceMejor = i;
            }
        }
        return indiceMejor;
    }
    public synchronized String getContenidoDeRuta(String ruta) {
        String texto = "";
        for (int i = 0; i < paquetes.tamano(); i++) {
            Paquete p = paquetes.obtener(i);
            if (p.getRuta().equals(ruta)) {
                texto = texto + p.toString() + "\n";
            }
        }
        return texto;
    }
    
   
    public synchronized Paquete buscarPorCodigo(String codigo) {
        for (int i = 0; i < paquetes.tamano(); i++) {
            Paquete p = paquetes.obtener(i);
            if (p.getCodigo().equals(codigo)) {
                return p;
            }
        }
        return null;
    }

    public synchronized void quitar(Paquete p) {
        paquetes.eliminar(p);
        notifyAll();
    }

    public synchronized int getOcupacion() {
        return paquetes.tamano();
    }

    public synchronized boolean estaLlena() {
        return paquetes.tamano() >= capacidad;
    }

    public synchronized String getContenido() {
        return paquetes.recorrerLi();
    }

    public synchronized void limpiar() {
        paquetes.limpiar();
        notifyAll();
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String getNombre() {
        return nombre;
    }
}
