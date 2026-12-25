package core.mesa;

public class Temporizador extends Thread {
    private volatile int segundos;
    private volatile boolean pausado;
    private volatile boolean activo;
    private int incremento;

    public Temporizador(int segundos, int incremento) {
        this.segundos = segundos;
        this.incremento = incremento;
        pausado = true;
        activo = true;
    }

    public void setSegundos(int segundos) {
        this.segundos = segundos;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getIncremento() {
        return incremento;
    }

    public boolean tiempoAgotado() {
        return segundos <= 0;
    }

    public void aumentar() {
        this.segundos += incremento;
    }

    public void pausar() {
        pausado = true;
    }

    public void reanudar() {
        pausado = false;
    }

    public void detener() {
        activo = false;
    }

    @Override
    public void run() {
        try {
            while (activo) {
                if (!pausado && segundos > 0) {
                    segundos--;
                }   
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            //consola.error("Temporizador interrumpido");
        }
    }
}