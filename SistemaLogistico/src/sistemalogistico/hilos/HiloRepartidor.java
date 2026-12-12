
package sistemalogistico.hilos;


import java.util.Random;
import sistemalogistico.estructuras.ListaEnlazada;
import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.EstadoPaq;
import sistemalogistico.modelo.EstadoRep;
import sistemalogistico.modelo.Estadisticas;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Registro;
import sistemalogistico.modelo.TransicionInvalidaException;

public class HiloRepartidor extends Thread {

    private int id;
    private String nombre;
    private int capacidad;
    private String ruta;
    private volatile EstadoRep estado = EstadoRep.DISPONIBLE;
    private volatile int totalEntregados = 0;
    private volatile int cantidadCarga = 0;
    private volatile Paquete entregandoAhora = null; 

    private ListaEnlazada<Paquete> carga = new ListaEnlazada<>(); 
    private ZonaLogistica expedicion;
    private ZonaLogistica entregados;
    private ZonaLogistica devueltos;
    private controlSimu control;
    private Registro registro;
    private Estadisticas estadisticas;
    private Random random = new Random();

    public HiloRepartidor(int id, String nombre, int capacidad, String ruta,
                          ZonaLogistica expedicion, ZonaLogistica entregados, ZonaLogistica devueltos,
                          controlSimu control, Registro registro, Estadisticas estadisticas) {
        super("Repartidor-" + id);
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.ruta = ruta;
        this.expedicion = expedicion;
        this.entregados = entregados;
        this.devueltos = devueltos;
        this.control = control;
        this.registro = registro;
        this.estadisticas = estadisticas;
    }

    @Override
    public void run() {
        try {
            while (isInterrupted() == false) {
                cargar();
                repartir();
                regresar();
            }
        } catch (InterruptedException e) {
            
        } catch (TransicionInvalidaException e) {
            registro.agregar("ERROR: " + e.getMessage());
        }
        estado = EstadoRep.FUERA_DE_SERVICIO;
        registro.agregar(nombre + " fuera de servicio");
    }

    private void cargar() throws InterruptedException {
        estado = EstadoRep.DISPONIBLE;
        while (carga.tamano() < capacidad) {
            control.esperarSiPausado();
            Paquete p = expedicion.sacarDeRuta(ruta);
            estado = EstadoRep.CARGANDO;
            synchronized (carga) {
                carga.agregar(p);
            }
            cantidadCarga = carga.tamano();
            registro.agregar(p.getCodigo() + " asignado a " + nombre + " (" + ruta + ") "
                    + cantidadCarga + "/" + capacidad);
        }
        registro.agregar(nombre + " LLENO " + capacidad + "/" + capacidad + " → inicia " + ruta);
    }

   
    private void repartir() throws InterruptedException, TransicionInvalidaException {
        estado = EstadoRep.EN_RUTA;
        for (int i = 0; i < carga.tamano(); i++) {
            carga.obtener(i).cambiarEstado(EstadoPaq.EN_REPARTO);
        }
        Thread.sleep(2000);

        while (carga.estaVacia() == false) {
            control.esperarSiPausado();
            Paquete p;
            synchronized (carga) {
                p = carga.eliminarEn(0);
            }
            entregandoAhora = p;
            estado = EstadoRep.ENTREGANDO;
            Thread.sleep(1000);

            if (random.nextInt(100) < 20) { 
                p.registrarIntentoFallido();
                if (p.getEstado() == EstadoPaq.DEVUELTO) {
                    devueltos.poner(p);
                    estadisticas.registrarDevuelto();
                    registro.agregar(p.getCodigo() + " → DEVUELTO (3 intentos fallidos)");
                } else {
                    registro.agregar(p.getCodigo() + " Intento " + p.getIntentos() + " → Cliente ausente");
                    p.cambiarEstado(EstadoPaq.EN_REPARTO);
                    synchronized (carga) {
                        carga.agregar(p);
                    }
                }
            } else {
                p.cambiarEstado(EstadoPaq.ENTREGADO);
                entregados.poner(p);
                totalEntregados++;
                estadisticas.registrarEntrega(p, id);
                registro.agregar(p.getCodigo() + " entregado por " + nombre);
            }
            entregandoAhora = null;
            cantidadCarga = carga.tamano();
            estado = EstadoRep.EN_RUTA;
        }
    }

   
    private void regresar() throws InterruptedException {
        estado = EstadoRep.REGRESANDO;
        registro.agregar(nombre + " regresando al centro");
        Thread.sleep(2000);
    }

   
    public Paquete buscarEnCarga(String codigo) {
        Paquete enMano = entregandoAhora;
        if (enMano != null && enMano.getCodigo().equals(codigo)) {
            return enMano;
        }
        synchronized (carga) {
            for (int i = 0; i < carga.tamano(); i++) {
                Paquete p = carga.obtener(i);
                if (p.getCodigo().equals(codigo)) {
                    return p;
                }
            }
        }
        return null;
    }

    public int getIdRep() { return id; }
    public String getNombre() { return nombre; }
    public int getCapacidad() { return capacidad; }
    public String getRuta() { return ruta; }
    public EstadoRep getEstado() { return estado; }
    public int getTotalEntregados() { return totalEntregados; }
    public int getCantidadCarga() { return cantidadCarga; }
}