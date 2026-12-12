
package sistemalogistico.hilos;


import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.EstadoPaq;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Registro;
import sistemalogistico.modelo.TransicionInvalidaException;

public class HiloEmpaquetador extends Thread {

    private int numero;
    private ZonaLogistica clasificacion;
    private ZonaLogistica empaquetado;
    private ZonaLogistica expedicion;
    private controlSimu control;
    private Registro registro;
    private volatile Paquete actual = null;

    public HiloEmpaquetador(int numero, ZonaLogistica clasificacion, ZonaLogistica empaquetado , ZonaLogistica expedicion, controlSimu control, Registro registro) {
        super("Empaquetador-" + numero);
        this.numero = numero;
        this.clasificacion = clasificacion;
        this.empaquetado = empaquetado;
        this.expedicion = expedicion;
        this.control = control;
        this.registro = registro;
    }

    @Override
    public void run() {
        while (isInterrupted() == false) {
            try {
                control.esperarSiPausado();
                Paquete p = clasificacion.sacar();
                actual = p;
                p.cambiarEstado(EstadoPaq.EMPAQUETANDO);
                empaquetado.poner(p); 
                registro.agregar(p.getCodigo() + " empaquetando (" + getName() + ")");

                Thread.sleep(p.getTiempoEmpaque()); 

                empaquetado.quitar(p);
                p.cambiarEstado(EstadoPaq.EMPAQUETADO);
                registro.agregar(p.getCodigo() + " empaquetado");

                p.cambiarEstado(EstadoPaq.EN_EXPEDICION);
                expedicion.poner(p);
                registro.agregar(p.getCodigo() + " en expedición (" + p.getRuta() + ")");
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