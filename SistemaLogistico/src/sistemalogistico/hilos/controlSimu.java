
package sistemalogistico.hilos;


public class controlSimu {

    private boolean pausado = false;

    public synchronized void pausar() {
        pausado = true;
    }

    public synchronized void reanudar() {
        pausado = false;
        notifyAll(); 
    }

   
    public synchronized void esperarSiPausado() throws InterruptedException {
        while (pausado) {
            wait();
        }
    }

    public synchronized boolean isPausado() {
        return pausado;
    }
}