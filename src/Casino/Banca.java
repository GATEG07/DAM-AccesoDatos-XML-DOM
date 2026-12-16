package Casino;

public class Banca {

    private int saldo;
    private boolean sinFondos = false;

    public Banca(int saldo) {
        this.saldo = saldo;
    }

    public synchronized void recibir(int cantidad) {
        saldo += cantidad;
    }

    public synchronized boolean pagar(int cantidad) {
        if (cantidad > saldo) {
            sinFondos = true;
            return false;
        }
        saldo -= cantidad;
        return true;
    }

    public synchronized int getSaldo() {
        return saldo;
    }

    public synchronized boolean estaSinFondos() {
        return sinFondos;
    }
}