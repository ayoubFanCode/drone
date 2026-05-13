package org.example.concurrente;

import org.example.basic.Drone;
import org.example.basic.Map;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

 // DisplayWorker - Dedicated thread for continuously refreshing the map display

public class DisplayWorker extends Thread {

    private Map map;
    private List<Drone> drones;
    private volatile boolean running;
    private Lock displayLock;
    private Condition displayCondition;
    private boolean[] allCompleted;
    private int totalDrones;

    public DisplayWorker(Map map, List<Drone> drones,
                         Lock displayLock, Condition displayCondition,
                         boolean[] allCompleted, int totalDrones) {
        this.map = map;
        this.drones = drones;
        this.running = true;
        this.displayLock = displayLock;
        this.displayCondition = displayCondition;
        this.allCompleted = allCompleted;
        this.totalDrones = totalDrones;
    }

     //Display the current state of the map and all drone positions.
    private void displayMap() {
        System.out.println("========================================");
        System.out.println("   Simulation Concurrente en cours...");
        System.out.println("========================================\n");

        System.out.println("Positions actuelles des drones:");
        for (int i = 0; i < drones.size(); i++) {
            Drone drone = drones.get(i);
            String status = allCompleted[i] ? "[TERMINÉ]" : "[EN COURS]";
            System.out.println("Drone " + i + " : " + drone.getPosition() + "  " + status);
        }
        System.out.println();

        System.out.println("Carte (hauteur: " + map.getHeight() +
                ", largeur: " + map.getWidth() + "):");
        System.out.println("====================");
        map.displayMap(drones);
        System.out.println("====================");
    }

     //Clear the console screen using ANSI escape codes.

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /**
      Wait for a signal from a drone thread (or timeout after 100ms).
      Returns false if the thread was interrupted.
     */
    private boolean synchronizeWithDrones() {
        displayLock.lock();
        try {
            displayCondition.await(100, TimeUnit.MILLISECONDS);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            displayLock.unlock();
        }
    }

    @Override
    public void run() {
        while (running) {
            // Wait for a drone to signal a state change (or timeout)
            if (!synchronizeWithDrones()) {
                break;
            }

            // Refresh the display
            clearScreen();
            displayMap();

            // Stop if all drones have finished
            synchronized (allCompleted) {
                boolean allDone = true;
                for (int i = 0; i < totalDrones; i++) {
                    if (!allCompleted[i]) {
                        allDone = false;
                        break;
                    }
                }
                if (allDone) {
                    running = false;
                }
            }
        }
    }

    /**
      Request the display thread to stop and wake it if waiting.
     */
    public void stopDisplay() {
        running = false;
        displayLock.lock();
        try {
            displayCondition.signalAll();
        } finally {
            displayLock.unlock();
        }
    }
}