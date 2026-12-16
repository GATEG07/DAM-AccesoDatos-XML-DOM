package Casino;

import java.util.Random;

public class Ruleta extends Thread {

    private Banca banca;
    private Random random = new Random();
    private int jugadoresActivos;
    private int apuestasHechas = 0;
    private int resultadosTerminados = 0;
    private int turno = 1;
    private int numeroGanador;
    private boolean resultadoDisponible = false;
    private boolean activa = true;

    public Ruleta(Banca banca, int jugadores) {
        this.banca = banca;
        jugadoresActivos = jugadores;
    }

    public synchronized boolean apostar(int turnoJugador, String nombre, int cantidad, String eleccion) {
        while (activa && (turnoJugador != turno || resultadoDisponible)) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                detener();
                return false;
            }
        }

        if (!activa) {
            return false;
        }

        banca.recibir(cantidad);
        apuestasHechas++;
        System.out.println(nombre + " apuesta " + cantidad + " euros " + eleccion);
        notifyAll();
        return true;
    }

    public synchronized int esperarResultado(int turnoJugador) {
        while (activa && (turnoJugador != turno || !resultadoDisponible)) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                detener();
                return -1;
            }
        }

        if (!activa) {
            return -1;
        }
        return numeroGanador;
    }

    public synchronized void terminarTurno() {
        resultadosTerminados++;
        notifyAll();
    }

    public synchronized void retirarJugador() {
        jugadoresActivos--;
        notifyAll();
    }

    public synchronized boolean estaActiva() {
        return activa;
    }

    public synchronized void detener() {
        activa = false;
        notifyAll();
    }

    @Override
    public void run() {
        while (estaActiva()) {
            try {
                Thread.sleep(3000);

                synchronized (this) {
                    while (activa && jugadoresActivos > 0 && apuestasHechas < jugadoresActivos) {
                        wait();
                    }

                    if (!activa || jugadoresActivos == 0) {
                        detener();
                        break;
                    }

                    numeroGanador = random.nextInt(37);
                    resultadoDisponible = true;
                    System.out.println("Resultado de la tirada: " + numeroGanador);
                    notifyAll();

                    while (activa && resultadosTerminados < apuestasHechas) {
                        wait();
                    }

                    if (!activa) {
                        break;
                    }

                    System.out.println("Saldo de la banca: " + banca.getSaldo() + " euros");

                    if (banca.estaSinFondos() || jugadoresActivos == 0) {
                        detener();
                        break;
                    }

                    turno++;
                    apuestasHechas = 0;
                    resultadosTerminados = 0;
                    resultadoDisponible = false;
                    System.out.println("\nTurno " + turno);
                    notifyAll();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                detener();
                break;
            }
        }
    }
}