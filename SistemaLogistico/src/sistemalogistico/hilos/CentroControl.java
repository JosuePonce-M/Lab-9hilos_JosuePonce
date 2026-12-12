
package sistemalogistico.hilos;

import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.Estadisticas;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Registro;
public class CentroControl {

    public static final String[] RUTAS = {"Ruta 1", "Ruta 2", "Ruta 3", "Ruta 4"};

    private ZonaLogistica recepcion = new ZonaLogistica("Recepción", 10);
    private ZonaLogistica almacen = new ZonaLogistica("Almacén", 20);
    private ZonaLogistica clasificacion = new ZonaLogistica("Clasificación", 10);
    private ZonaLogistica empaquetado = new ZonaLogistica("Empaquetado", 8);
    private ZonaLogistica expedicion = new ZonaLogistica("Expedición", 15);
    private ZonaLogistica entregados = new ZonaLogistica("Entregados", Integer.MAX_VALUE);
    private ZonaLogistica devueltos = new ZonaLogistica("Devueltos", Integer.MAX_VALUE);

    private controlSimu control = new controlSimu();
    private Registro registro = new Registro();
    private Estadisticas estadisticas = new Estadisticas(4);

    private HiloRecepcion hiloRecepcion;
    private HiloAlmacen hiloAlmacen;
    private HiloClasific[] clasificadores;
    private HiloEmpaquetador[] empaquetadores;
    private HiloRepartidor[] repartidores;

    private boolean corriendo = false;
    private boolean hilosUsados = false;

    public CentroControl() {
        crearHilos();
    }

    private void crearHilos() {
        hiloRecepcion = new HiloRecepcion(recepcion, control, registro, estadisticas);
        hiloAlmacen = new HiloAlmacen(recepcion, almacen, control, registro);

        clasificadores = new HiloClasific[3];
        for (int i = 0; i < clasificadores.length; i++) {
            clasificadores[i] = new HiloClasific(i + 1, almacen, clasificacion, control, registro);
        }

        empaquetadores = new HiloEmpaquetador[2];
        for (int i = 0; i < empaquetadores.length; i++) {
            empaquetadores[i] = new HiloEmpaquetador(i + 1, clasificacion, empaquetado,
                    expedicion, control, registro);
        }

        repartidores = new HiloRepartidor[4];
        repartidores[0] = new HiloRepartidor(1, "Pedro", 5, RUTAS[0], expedicion, entregados,
                devueltos, control, registro, estadisticas);
        repartidores[1] = new HiloRepartidor(2, "Juan", 4, RUTAS[1], expedicion, entregados,
                devueltos, control, registro, estadisticas);
        repartidores[2] = new HiloRepartidor(3, "Jose", 6, RUTAS[2], expedicion, entregados,
                devueltos, control, registro, estadisticas);
        repartidores[3] = new HiloRepartidor(4, "Luis", 5, RUTAS[3], expedicion, entregados,
                devueltos, control, registro, estadisticas);
    }

    public synchronized void iniciar() {
        if (corriendo) {
            registro.agregar("La simulación ya está en marcha");
            return;
        }
        if (hilosUsados) {
            crearHilos();
        }
        control.reanudar();
        hiloRecepcion.start();
        hiloAlmacen.start();
        for (int i = 0; i < clasificadores.length; i++) {
            clasificadores[i].start();
        }
        for (int i = 0; i < empaquetadores.length; i++) {
            empaquetadores[i].start();
        }
        for (int i = 0; i < repartidores.length; i++) {
            repartidores[i].start();
        }
        corriendo = true;
        hilosUsados = true;
        registro.agregar(" Simulación iniciada ");
    }

    public synchronized void pausar() {
        if (corriendo) {
            control.pausar();
            registro.agregar("Simulación en pausa ");
        }
    }

    public synchronized void reanudar() {
        if (corriendo) {
            control.reanudar();
            registro.agregar(" Simulación reanudada ");
        }
    }

    
    public synchronized void detener() {
        if (corriendo == false) {
            return;
        }
        control.reanudar(); 
        hiloRecepcion.interrupt();
        hiloAlmacen.interrupt();
        for (int i = 0; i < clasificadores.length; i++) {
            clasificadores[i].interrupt();
        }
        for (int i = 0; i < empaquetadores.length; i++) {
            empaquetadores[i].interrupt();
        }
        for (int i = 0; i < repartidores.length; i++) {
            repartidores[i].interrupt();
        }

        esperarFin(hiloRecepcion);
        esperarFin(hiloAlmacen);
        for (int i = 0; i < clasificadores.length; i++) {
            esperarFin(clasificadores[i]);
        }
        for (int i = 0; i < empaquetadores.length; i++) {
            esperarFin(empaquetadores[i]);
        }
        for (int i = 0; i < repartidores.length; i++) {
            esperarFin(repartidores[i]);
        }
        corriendo = false;
        registro.agregar("Simulación detenida ");
    }

    private void esperarFin(Thread hilo) {
        try {
            hilo.join(1000);
        } catch (InterruptedException e) {
           
        }
    }

    public synchronized void reiniciar() {
        detener();
        recepcion.limpiar();
        almacen.limpiar();
        clasificacion.limpiar();
        empaquetado.limpiar();
        expedicion.limpiar();
        entregados.limpiar();
        devueltos.limpiar();
        estadisticas.reiniciar();
        HiloRecepcion.reiniciarContador();
        registro.limpiar();
        iniciar();
    }

    
    public String buscarPaquete(String codigo) {
        ZonaLogistica[] zonas = {recepcion, almacen, clasificacion, empaquetado,
                                 expedicion, entregados, devueltos};
        for (int i = 0; i < zonas.length; i++) {
            Paquete p = zonas[i].buscarPorCodigo(codigo);
            if (p != null) {
                return p.getFicha() + "\nUbicación:   " + zonas[i].getNombre();
            }
        }
        for (int i = 0; i < clasificadores.length; i++) {
            Paquete p = clasificadores[i].getActual();
            if (p != null && p.getCodigo().equals(codigo)) {
                return p.getFicha() + "\nUbicación:   " + clasificadores[i].getName();
            }
        }
        for (int i = 0; i < repartidores.length; i++) {
            Paquete p = repartidores[i].buscarEnCarga(codigo);
            if (p != null) {
                return p.getFicha() + "\nUbicación:   Vehículo de " + repartidores[i].getNombre();
            }
        }
        return null;
    }

    public ZonaLogistica getRecepcion() { return recepcion; }
    public ZonaLogistica getAlmacen() { return almacen; }
    public ZonaLogistica getClasificacion() { return clasificacion; }
    public ZonaLogistica getEmpaquetado() { return empaquetado; }
    public ZonaLogistica getExpedicion() { return expedicion; }
    public Registro getRegistro() { return registro; }
    public Estadisticas getEstadisticas() { return estadisticas; }
    public HiloClasific[] getClasificadores() { return clasificadores; }
    public HiloEmpaquetador[] getEmpaquetadores() { return empaquetadores; }
    public HiloRepartidor[] getRepartidores() { return repartidores; }
    public synchronized boolean isCorriendo() { return corriendo; }
    public boolean isPausado() { return control.isPausado(); }
}