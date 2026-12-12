
package sistemalogistico.hilos;


import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.EstadoPaq;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Registro;
import sistemalogistico.modelo.TransicionInvalidaException;

public class HiloAlmacen extends Thread {

    private ZonaLogistica recepcion;
    private ZonaLogistica almacen;
    private controlSimu control;
    private Registro registro;

    public HiloAlmacen(ZonaLogistica recepcion, ZonaLogistica almacen ,  controlSimu control, Registro registro) {
        super("Almacenero");
        this.recepcion = recepcion;
        this.almacen = almacen;
        this.control = control;
        this.registro = registro;
    }

    @Override
    public void run() {
        while (isInterrupted() == false) {
            try {
                control.esperarSiPausado();
                Paquete p = recepcion.sacar();          
                p.cambiarEstado(EstadoPaq.ALMACENADO);
                Thread.sleep(500);
                almacen.poner(p);                      
                registro.agregar(p.getCodigo() + " almacenado");
            } catch (InterruptedException e) {
                break;
            } catch (TransicionInvalidaException e) {
                registro.agregar("ERROR: " + e.getMessage());
            }
        }
    }
}