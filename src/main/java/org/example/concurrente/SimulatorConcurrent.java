package org.example.concurrente;

import org.example.basic.Drone;
import org.example.basic.FileReader;
import org.example.basic.Map;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class SimulatorConcurrent {

    private Map map;
    private List<Drone> drones;
    private String configFile;

    // Shared synchronization objects
    private Lock mapLock;
    private Lock displayLock;
    private Condition displayCondition;
    private boolean[] allCompleted;

    // Worker threads
    private List<DroneWorker> droneWorkers;
    private DisplayWorker displayWorker;

    public SimulatorConcurrent(String configFile) {
        this.configFile = configFile;
        this.mapLock = new ReentrantLock();
        this.displayLock = new ReentrantLock();
        this.displayCondition = displayLock.newCondition();
        this.droneWorkers = new ArrayList<>();
    }

    // main

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("  Simulateur de Flotte de Drones");
        System.out.println("      Version Concurrente");
        System.out.println("======================================\n");

        String filename = "drones.txt";
        if (args.length > 0) {
            filename = args[0];
        }

        try {
            SimulatorConcurrent simulator = new SimulatorConcurrent(filename);
            simulator.initializeThreads();
            simulator.startSimulation();
            simulator.waitForCompletion();
            simulator.displayResults();

        } catch (IOException e) {
            System.err.println("Erreur de lecture du fichier : " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("Simulation interrompue : " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    // initializeThreads

    /**
      Load configuration, build the map, create all worker threads.
      Threads are created here but NOT started yet.
     */
    public void initializeThreads() throws IOException {
        System.out.println("Initialisation de la simulation concurrente...\n");

        // Read configuration file
        FileReader reader = new FileReader();
        reader.readConfiguration(configFile);

        drones = reader.getDrones();
        int width  = reader.getMapWidth();
        int height = reader.getMapHeight();

        // Completion flags, one per drone
        allCompleted = new boolean[drones.size()];

        System.out.println("Configuration :");
        System.out.println("  Carte   : " + width + " x " + height);
        System.out.println("  Drones  : " + drones.size());
        System.out.println();

        // Build map and place drones / obstacles
        map = new Map(width, height);
        for (Drone drone : drones) {
            map.placeDrone(drone);
        }
        map.addObstacles(drones);

        // Show initial state
        System.out.println("État initial :");
        System.out.println("Hauteur carte : " + height + "  Largeur carte : " + width);
        for (int i = 0; i < drones.size(); i++) {
            Drone d = drones.get(i);
            System.out.println("Drone " + i + " : Position : " + d.getPosition()
                    + " | Commandes : " + d.getCommands());
        }
        System.out.println("\n====================");
        map.displayMap(drones);
        System.out.println("====================\n");

        // Create the display worker thread
        displayWorker = new DisplayWorker(
                map, drones, displayLock, displayCondition, allCompleted, drones.size()
        );

        // Create one DroneWorker thread per drone
        for (int i = 0; i < drones.size(); i++) {
            DroneWorker worker = new DroneWorker(
                    drones.get(i), map, i,
                    mapLock, displayLock, displayCondition,
                    allCompleted, drones.size()
            );
            droneWorkers.add(worker);
        }

        System.out.println("Appuyez sur Entrée pour démarrer la simulation...");
        try { System.in.read(); } catch (IOException ignored) {}
    }

    // startSimulation

    /**
      Start the display thread first, then stagger-start all drone threads.
     */
    public void startSimulation() throws InterruptedException {
        System.out.println("\nDémarrage de la simulation concurrente...\n");

        // Start display thread first so it's ready before drones begin moving
        displayWorker.start();
        Thread.sleep(100);

        // Start each drone thread with a small stagger
        for (DroneWorker worker : droneWorkers) {
            worker.start();
            Thread.sleep(50);
        }
    }

    // waitForCompletion

    /**
      Block until all drone threads and the display thread have finished.
     */
    public void waitForCompletion() throws InterruptedException {
        // Wait for every drone thread to finish
        for (DroneWorker worker : droneWorkers) {
            worker.join();
        }

        // Give the display thread a moment to render the final state
        Thread.sleep(1000);

        // Stop the display thread gracefully
        displayWorker.stopDisplay();
        displayWorker.join();
    }

    // displayResults

    /**
      Print the final positions of all drones and render the final map.
     */
    public void displayResults() {
        System.out.println("\n========================================");
        System.out.println("        Simulation Terminée !");
        System.out.println("========================================\n");

        System.out.println("Positions finales des drones :");
        for (int i = 0; i < drones.size(); i++) {
            System.out.println("Drone " + i + " : " + drones.get(i).getPosition());
        }
        System.out.println();

        System.out.println("Carte finale :");
        System.out.println("====================");
        map.displayMap(drones);
        System.out.println("====================");
    }
}