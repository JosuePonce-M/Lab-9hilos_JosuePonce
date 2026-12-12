
package sistemalogistico.modelo;

public class Paquete {

    private String codigo;
    private String cliente;
    private String direccion;
    private String ciudad;
    private double peso;
    private Prioridad prioridad;
    private EstadoPaq estado;
    private String ruta;
    private int intentos;
    private long tiempoCreacion;

    public Paquete(String codigo, String cliente, String direccion, String ciudad, double peso, Prioridad prioridad) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.peso = peso;
        this.prioridad = prioridad;
        this.estado = EstadoPaq.RECIBIDO;
        this.ruta = "Sin asignar";
        this.intentos = 0;
        this.tiempoCreacion = System.currentTimeMillis();
    }

    
    public synchronized void cambiarEstado(EstadoPaq nuevo) throws TransicionInvalidaException {
        if (estado.puedeCambiarA(nuevo) == false) {
            throw new TransicionInvalidaException(
                codigo + ": no puede pasar de " + estado + " a " + nuevo);
        }
        estado = nuevo;
    }

   
    public synchronized void registrarIntentoFallido() throws TransicionInvalidaException {
        intentos++;
        if (intentos >= 3) {
            cambiarEstado(EstadoPaq.DEVUELTO);
        } else {
            cambiarEstado(EstadoPaq.NUEVO_INTENTO);
        }
    }

   
    public int getTiempoEmpaque() {
        if (peso <= 2) {
            return 1000;
        } else if (peso <= 5) {
            return 2000;
        } else {
            return 3000;
        }
    }

    public String getCodigo() { return codigo; }
    public String getCliente() { return cliente; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public double getPeso() { return peso; }
    public Prioridad getPrioridad() { return prioridad; }
    public synchronized EstadoPaq getEstado() { return estado; }
    public synchronized String getRuta() { return ruta; }
    public synchronized void setRuta(String ruta) { this.ruta = ruta; }
    public synchronized int getIntentos() { return intentos; }
    public long getTiempoCreacion() { return tiempoCreacion; }

    
    public synchronized String getFicha() {
        return "Código:      " + codigo + "\n"
                + "Cliente:     " + cliente + "\n"
                + "Dirección:   " + direccion + "\n"
                + "Ciudad:      " + ciudad + "\n"
                + "Peso:        " + peso + " kg\n"
                + "Prioridad:   " + prioridad + "\n"
                + "Estado:      " + estado + "\n"
                + "Ruta:        " + ruta + "\n"
                + "Intentos:    " + intentos;
    }

    @Override
    public String toString() {
        return codigo + " [" + prioridad + "]";
    }
}