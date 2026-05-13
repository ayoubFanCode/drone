package org.example;

import org.example.basic.SimulatorBasic;
import org.example.concurrente.SimulatorConcurrent;
import org.example.communicante.DroneServer;
import org.example.communicante.DroneClient;

import java.util.Scanner;

/**
  Main entry point for the Drone Simulator.
  Provides a menu to choose between the three simulation modes.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n" + "=".repeat(40));
            System.out.println("      SIMULATEUR DE FLOTTE DE DRONES");
            System.out.println("=".repeat(40));
            System.out.println("1 : Mode Basique (version séquentielle)");
            System.out.println("2 : Mode Concurrent (version avec threads)");
            System.out.println("3 : Mode Serveur (version réseau)");
            System.out.println("4 : Mode Client (version réseau)");
            System.out.println("0 : Quitter");
            System.out.println("=".repeat(40));
            System.out.print("Choisissez le mode à exécuter : ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("\nLancement du Mode Basique...");
                    SimulatorBasic.main(new String[0]);
                    break;
                case "2":
                    System.out.println("\nLancement du Mode Concurrent...");
                    SimulatorConcurrent.main(new String[0]);
                    break;
                case "3":
                    System.out.println("\nLancement du Mode Serveur...");
                    DroneServer.main(new String[0]);
                    break;
                case "4":
                    System.out.println("\nLancement du Mode Client...");
                    DroneClient.main(new String[0]);
                    break;
                case "0":
                    System.out.println("Fermeture du simulateur. Au revoir !");
                    running = false;
                    break;
                default:
                    System.out.println("Choix invalide. Veuillez réessayer.");
            }
        }
        scanner.close();
    }
}
