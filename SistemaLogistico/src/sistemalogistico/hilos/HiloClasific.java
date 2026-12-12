
package sistemalogistico.hilos;


import java.util.Random;
import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.EstadoPaq;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Registro;
import sistemalogistico.modelo.TransicionInvalidaException;

public class HiloClasific extends Thread {

    private int numero;
    private ZonaLogistica almacen;
    private ZonaLogistica clasificacion;
    private controlSimu control;
    private Registro registro;
    private Random random = new Random();
    private volatile Paquete actual = null; 

    public HiloClasific(int numero, ZonaLogistica almacen, ZonaLogistica clasificacion, controlSimu control, Registro registro) {
        super("Clasificador-" + numero);
        this.numero = numero;
        this.almacen = almacen;
        this.clasificacion = clasificacion;
        this.control = control;
        this.registro = registro;
    }

   
    private String asignarRuta(String ciudad) {
        switch (ciudad) {
            case "Tegucigalpa":
            case "Comayagüela":
                return "Ruta 1";
            case "San Pedro Sula":
            case "Choloma":
                return "Ruta 2";
            case "La Ceiba":
            case "Tela":
                return "Ruta 3";
            default:
                return "Ruta 4"; 
        }
    }

    @Override
    public void run() {
        while (isInterrupted() == false) {
            try {
                control.esperarSiPausado();
                Paquete p = almacen.sacar();
                actual = p;
                p.cambiarEstado(EstadoPaq.CLASIFICANDO);
                registro.agregar(p.getCodigo() + " tomado por " + getName());

                Thread.sleep(1000 + random.nextInt(1001));

                String ruta = asignarRuta(p.getCiudad());
                p.setRuta(ruta);
                p.cambiarEstado(EstadoPaq.CLASIFICADO);
                clasificacion.poner(p);
                registro.agregar(p.getCodigo() + " clasificado → " + ruta);
                actual = null;
            } catch (InterruptedException e) {
                break;
            } catch (TransicionInvalidaException e) {
                registro.agregar("ERROR: " + e.getMessage());
            }
        }
    }

    public Paquete getActual() {
        return actual;
    }

    public int getNumero() {
        return numero;
    }
}
