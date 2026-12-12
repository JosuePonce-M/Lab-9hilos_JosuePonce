
package sistemalogistico.modelo;


import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import sistemalogistico.estructuras.ListaEnlazada;

public class Registro {

    private static final int MAX_LINEAS = 200;
    private ListaEnlazada<String> lineas = new ListaEnlazada<>();
    private DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss");

    public synchronized void agregar(String mensaje) {
        String hora = LocalTime.now().format(formato);
        lineas.agregar(hora + " | " + mensaje);
        if (lineas.tamano() > MAX_LINEAS) {
            lineas.eliminarEn(0);
        }
    }

    public synchronized String getTexto() {
        return lineas.recorrerLi();
    }

    public synchronized void limpiar() {
        lineas.limpiar();
    }
}