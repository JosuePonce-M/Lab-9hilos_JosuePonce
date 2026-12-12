
package sistemalogistico.hilos;


import java.util.Random;
import sistemalogistico.estructuras.ZonaLogistica;
import sistemalogistico.modelo.Estadisticas;
import sistemalogistico.modelo.Paquete;
import sistemalogistico.modelo.Prioridad;
import sistemalogistico.modelo.Registro;

public class HiloRecepcion extends Thread {

    private ZonaLogistica recepcion;
    private controlSimu control;
    private Registro registro;
    private Estadisticas estadisticas;
    private Random random = new Random();
    private static int contador = 0;

    private String[] clientes = {
        "Carlos Mejía", "María Fernanda Reyes", "José Luis Banegas",
        "Ana Lucía Zelaya", "Kevin Andrés Cruz", "Daniela Murillo",
        "Luis Fernando Ordóñez", "Gabriela Castillo", "Jorge Alberto Pineda",
        "Sofía Valladares", "Óscar Rivera", "Valeria Hernández"
    };

    private String[] ciudades = {
        "Tegucigalpa", "Comayagüela", "San Pedro Sula", "Choloma",
        "La Ceiba", "Tela", "Choluteca", "Comayagua"
    };

    private String[] calles = {
        "Barrio El Centro", "Colonia Las Flores", "Colonia Kennedy",
        "Barrio Abajo", "Colonia Palmira", "Residencial Los Pinos",
        "Barrio Guadalupe", "Colonia Miraflores"
    };

    public HiloRecepcion(ZonaLogistica recepcion, controlSimu control, Registro registro, Estadisticas estadisticas) {
        super("Recepcion");
        this.recepcion = recepcion;
        this.control = control;
        this.registro = registro;
        this.estadisticas = estadisticas;
    }

    // Lo llama REINICIAR para empezar otra vez desde PKG-001
    public static void reiniciarContador() {
        contador = 0;
    }

    private Paquete generarPaquete() {
        contador++;
        String codigo = String.format("PKG-%03d", contador);
        String cliente = clientes[random.nextInt(clientes.length)];
        String ciudad = ciudades[random.nextInt(ciudades.length)];
        String direccion = calles[random.nextInt(calles.length)] + ", casa #" + (1 + random.nextInt(300));
        double peso = Math.round((0.5 + random.nextDouble() * 7.5) * 10) / 10.0; 
        Prioridad prioridad = Prioridad.values()[random.nextInt(Prioridad.values().length)];
        return new Paquete(codigo, cliente, direccion, ciudad, peso, prioridad);
    }

    @Override
    public void run() {
        registro.agregar("Recepción iniciada");
        while (isInterrupted() == false) {
            try {
                control.esperarSiPausado();
                Paquete p = generarPaquete();
                recepcion.poner(p); 
                estadisticas.registrarGenerado();
                registro.agregar(p.getCodigo() + " recibido (" + p.getCiudad()
                        + ", " + p.getPeso() + " kg, " + p.getPrioridad() + ")");
               Thread.sleep(300 + random.nextInt(501));
            } catch (InterruptedException e) {
                break; 
            }
        }
        registro.agregar("Recepción detenida");
    }
}
