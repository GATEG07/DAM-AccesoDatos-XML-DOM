package MiniShell;

import java.io.IOException;
import java.util.Scanner;

public class MiniShellAmpliacion {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        int cantidad = 0;

        while (cantidad < 3) {
            System.out.print("Cuantos programas quieres ejecutar (minimo 3): ");
            cantidad = teclado.nextInt();
        }

        teclado.nextLine();

        String[] programas = new String[cantidad];
        Process[] procesos = new Process[cantidad];

        for (int i = 0; i < programas.length; i++) {
            System.out.print("Programa " + (i + 1) + ": ");
            programas[i] = teclado.nextLine();
        }

        for (int i = 0; i < procesos.length; i++) {
            try {
                ProcessBuilder pb = new ProcessBuilder(programas[i]);
                procesos[i] = pb.start();

            } catch (IOException e) {
                System.out.println("No se ha podido iniciar " + programas[i]);
            }
        }

        for (int i = 0; i < procesos.length; i++) {
            if (procesos[i] != null) {
                ProcessHandle handle = procesos[i].toHandle();

                System.out.println("Programa: " + programas[i]);
                System.out.println("PID: " + handle.pid());
                System.out.println("Activo: " + handle.isAlive());
            }
        }

        try {
            for (int i = 0; i < procesos.length; i++) {
                if (procesos[i] != null) {
                    int codigo = procesos[i].waitFor();

                    System.out.println("Programa: " + programas[i]);
                    System.out.println("Codigo de salida: " + codigo);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("La espera ha sido interrumpida");
        }
    }
}