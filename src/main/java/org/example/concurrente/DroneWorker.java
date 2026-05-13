package org.example.concurrente;

import org.example.basic.Drone;
import org.example.basic.Map;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

/**
  DroneWorker - Thread that executes drone commands concurrently
 */
public class DroneWorker extends Thread {

    private Drone drone;
    private Map map;
    private int droneId;
    private Lock mapLock;
    private Lock displayLock;
    private Condition displayCondition;
    private boolean[] allCompleted;
    private int totalDrones;

    public DroneWorker(Drone drone, Map map, int droneId,
                       Lock mapLock, Lock displayLock,
                       Condition displayCondition,
                       boolean[] allCompleted, int totalDrones) {
        this.drone = drone;
        this.map = map;
        this.droneId = droneId;
        this.mapLock = mapLock;
        this.displayLock = displayLock;
        this.displayCondition = displayCondition;
        this.allCompleted = allCompleted;
        this.totalDrones = totalDrones;
    }

    /**
      Execute all movements for this drone, one command at a time.
      The map is locked during each move to prevent race conditions.
     */
    private void executeMovements() {
        String commands = drone.getCommands();

        for (int i = 0; i < commands.length(); i++) {
            char command = commands.charAt(i);

            // Lock the map while moving to prevent concurrent modifications
            mapLock.lock();
            try {
                drone.move(command, map);
            } finally {
                mapLock.unlock();
            }

            // Notify the display thread after each move
            synchronizeWithDisplay();

            // Small delay to make movements visible on screen
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
      Signal the display thread that a movement has been made.
      Also checks if all drones are done and sends a final signal.
     */
    private void synchronizeWithDisplay() {
        displayLock.lock();
        try {
            displayCondition.signalAll();
        } finally {
            displayLock.unlock();
        }
    }

    @Override
    public void run() {
        // Execute all drone movements
        executeMovements();

        // Mark this drone as completed
        synchronized (allCompleted) {
            allCompleted[droneId] = true;

            // If all drones are done, send one final signal to wake display thread
            boolean allDone = true;
            for (int i = 0; i < totalDrones; i++) {
                if (!allCompleted[i]) {
                    allDone = false;
                    break;
                }
            }
            if (allDone) {
                synchronizeWithDisplay();
            }
        }
    }
}