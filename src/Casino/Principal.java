package Casino;

public class Principal {

    public static void main(String[] args) {
        Banca banca = new Banca(50000);
        Ruleta ruleta = new Ruleta(banca, 12);
        Jugador[] jugadores = new Jugador[12];

        for (int i = 0; i < 4; i++) {
            jugadores[i] = new Jugador(1, ruleta, banca);
            jugadores[i].setName("JugadorNumero " + (i + 1));
            jugadores[i + 4] = new Jugador(2, ruleta, banca);
            jugadores[i + 4].setName("JugadorParImpar " + (i + 5));
            jugadores[i + 8] = new Jugador(3, ruleta, banca);
            jugadores[i + 8].setName("JugadorMartingala " + (i + 9));
        }

        System.out.println("Turno 1");
        ruleta.start();

        for (int i = 0; i < jugadores.length; i++) {
            jugadores[i].start();
        }

        try {
            ruleta.join();
            for (int i = 0; i < jugadores.length; i++) {
                jugadores[i].join();
            }
            System.out.println("Simulacion finalizada");
            System.out.println("Saldo final de la banca: " + banca.getSaldo() + " euros");
        } catch (InterruptedException e) {
            ruleta.detener();
            ruleta.interrupt();
            for (int i = 0; i < jugadores.length; i++) {
                jugadores[i].interrupt();
            }
            Thread.currentThread().interrupt();
            System.out.println("Simulacion interrumpida");
        }
    }
}