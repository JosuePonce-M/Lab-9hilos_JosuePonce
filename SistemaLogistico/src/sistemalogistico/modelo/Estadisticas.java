
package sistemalogistico.modelo;


public class Estadisticas {

    private int generados;
    private int entregados;
    private int devueltos;
    private long sumaTiempos; 
    private int[] entregasPorRepartidor;

    public Estadisticas(int cantidadRepartidores) {
        entregasPorRepartidor = new int[cantidadRepartidores];
    }

    public synchronized void registrarGenerado() {
        generados++;
    }

    public synchronized void registrarEntrega(Paquete p, int numRepartidor) {
        entregados++;
        sumaTiempos += System.currentTimeMillis() - p.getTiempoCreacion();
        entregasPorRepartidor[numRepartidor - 1]++;
    }

    public synchronized int getEntregasRepartidor(int numRepartidor) {
        return entregasPorRepartidor[numRepartidor - 1];
    }

    public synchronized void registrarDevuelto() {
        devueltos++;
    }

    public synchronized int getEnProceso() {
        return generados - entregados - devueltos;
    }

    public synchronized double getPromedioSegundos() {
        if (entregados == 0) {
            return 0;
        }
        return (sumaTiempos / 1000.0) / entregados;
    }

  
    public synchronized String getResumen(int pendientes) {
        String texto = "Paquetes generados: " + generados + "\n"
                + "Entregados: " + entregados + "\n"
                + "Devueltos: " + devueltos + "\n"
                + "En proceso: " + (getEnProceso() - pendientes) + "\n"
                + "Pendientes: " + pendientes + "\n\n"
                + "Tiempo promedio: " + String.format("%.1f", getPromedioSegundos()) + " s\n\n";
        for (int i = 0; i < entregasPorRepartidor.length; i++) {
            texto += "Repartidor " + (i + 1) + ": " + entregasPorRepartidor[i] + "\n";
        }
        return texto;
    }

    public synchronized void reiniciar() {
        generados = 0;
        entregados = 0;
        devueltos = 0;
        sumaTiempos = 0;
        for (int i = 0; i < entregasPorRepartidor.length; i++) {
            entregasPorRepartidor[i] = 0;
        }
    }
}
