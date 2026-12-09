package MiniShell;

import java.io.IOException;
import java.util.Scanner;

public class MiniShell {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        System.out.print("Primer programa: ");
        String programa1 = teclado.nextLine();

        System.out.print("Segundo programa: ");
        String programa2 = teclado.nextLine();

        ProcessBuilder pb1 = new ProcessBuilder(programa1);
        ProcessBuilder pb2 = new ProcessBuilder(programa2);

        Process proceso1 = null;
        Process proceso2 = null;

        try {
            proceso1 = pb1.start();
        } catch (IOException e) {
            System.out.println("No se ha podido iniciar " + programa1);
        }

        try {
            proceso2 = pb2.start();
        } catch (IOException e) {
            System.out.println("No se ha podido iniciar " + programa2);
        }

        if (proceso1 != null) {
            ProcessHandle handle1 = proceso1.toHandle();

            System.out.println("Programa: " + programa1);
            System.out.println("PID 1: " + handle1.pid());
            System.out.println("Activo 1: " + handle1.isAlive());
        }

        if (proceso2 != null) {
            ProcessHandle handle2 = proceso2.toHandle();

            System.out.println("Programa: " + programa2);
            System.out.println("PID 2: " + handle2.pid());
            System.out.println("Activo 2: " + handle2.isAlive());
        }

        try {
            if (proceso1 != null) {
                int codigo1 = proceso1.waitFor();
                System.out.println("Codigo de salida 1: " + codigo1);
            }

            if (proceso2 != null) {
                int codigo2 = proceso2.waitFor();
                System.out.println("Codigo de salida 2: " + codigo2);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("La espera ha sido interrumpida");
        }
    }
}