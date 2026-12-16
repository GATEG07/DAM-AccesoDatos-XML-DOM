package Casino;

import java.util.Random;

public class Jugador extends Thread {

    private int tipo;
    private Ruleta ruleta;
    private Banca banca;
    private Random random = new Random();
    private int saldo = 1000;
    private int apuesta = 10;
    private int numeroMartingala;

    public Jugador(int tipo, Ruleta ruleta, Banca banca) {
        this.tipo = tipo;
        this.ruleta = ruleta;
        this.banca = banca;
        numeroMartingala = random.nextInt(36) + 1;
    }

    @Override
    public void run() {
        int turno = 1;

        while (ruleta.estaActiva() && !isInterrupted()) {
            if (saldo < apuesta) {
                System.out.println(getName() + " se retira con " + saldo + " euros");
                ruleta.retirarJugador();
                return;
            }

            int elegido;
            String eleccion;

            if (tipo == 1) {
                elegido = random.nextInt(36) + 1;
                eleccion = "al numero " + elegido;
            } else if (tipo == 2) {
                elegido = random.nextInt(2);
                if (elegido == 0) {
                    eleccion = "a PAR";
                } else {
                    eleccion = "a IMPAR";
                }
            } else {
                elegido = numeroMartingala;
                eleccion = "al numero " + elegido;
            }

            if (!ruleta.apostar(turno, getName(), apuesta, eleccion)) {
                return;
            }
            saldo -= apuesta;

            int resultado = ruleta.esperarResultado(turno);
            if (resultado == -1) {
                return;
            }

            boolean gana = false;
            int premio;

            if (tipo == 2) {
                premio = apuesta * 2;
                if (resultado != 0 && resultado % 2 == elegido) {
                    gana = true;
                }
            } else {
                premio = apuesta * 36;
                if (resultado == elegido) {
                    gana = true;
                }
            }

            if (gana) {
                if (banca.pagar(premio)) {
                    saldo += premio;
                    System.out.println(getName() + " gana " + premio + " euros");
                } else {
                    System.out.println(getName() + " gana, pero la banca no puede pagar " + premio + " euros");
                }
            } else {
                System.out.println(getName() + " pierde " + apuesta + " euros");
            }

            System.out.println(getName() + " tiene " + saldo + " euros");

            if (tipo == 3) {
                if (gana) {
                    apuesta = 10;
                } else {
                    apuesta *= 2;
                }
            }

            ruleta.terminarTurno();
            turno++;
        }

        if (isInterrupted()) {
            ruleta.detener();
        }
    }
}