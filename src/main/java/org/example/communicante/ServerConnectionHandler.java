package org.example.communicante;


import org.example.basic.Drone;
import org.example.basic.Map;
import org.example.concurrente.DisplayWorker;
import org.example.concurrente.DroneWorker;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
  ServerConnectionHandler - Handles one client connection end-to-end:
  parse → validate → simulate → send results.
 */
public class ServerConnectionHandler implements Runnable {

    private Socket socket;

    // Parsed simulation data
    private int mapWidth;
    private int mapHeight;
    private List<Drone> drones;

    // Simulation state
    private Map map;
    private boolean[] allCompleted;
    private Lock mapLock;
    private Lock displayLock;
    private Condition displayCondition;

    public ServerConnectionHandler(Socket socket) {
        this.socket = socket;
        this.drones = new ArrayList<>();
        this.mapLock = new ReentrantLock();
        this.displayLock = new ReentrantLock();
        this.displayCondition = displayLock.newCondition();
    }

    // handleClientConnection

    /**
      Top-level orchestrator: read → validate → simulate → respond.
     */
    public void handleClientConnection(BufferedReader input, PrintWriter output)
            throws IOException, InterruptedException {

        // 1. Parse incoming data
        if (!parseClientData(input)) {
            output.println("ERROR: Données invalides");
            return;
        }

        // 2. Validate
        if (!validateData()) {
            output.println("ERROR: Validation échouée");
            return;
        }

        // 3. Build map
        map = new Map(mapWidth, mapHeight);
        for (Drone drone : drones) {
            map.placeDrone(drone);
        }
        map.addObstacles(drones);

        // 4. Run concurrent simulation
        executeSimulation();

        // 5. Send results back to client
        sendResults(output);
    }

    // parseClientData

    /**
      Read and parse the protocol sent by the client:
        Line 1 : "WIDTH HEIGHT"
        Line 2 : "NUM_DRONES"
       Lines 3+: "X Y ORIENTATION COMMANDS"
     
      @return true if parsing succeeded, false on format error
     */
    public boolean parseClientData(BufferedReader input) throws IOException {
        try {
            // Line 1 – map dimensions
            String dimLine = input.readLine();
            if (dimLine == null) return false;
            String[] dims = dimLine.trim().split("\\s+");
            mapWidth  = Integer.parseInt(dims[0]);
            mapHeight = Integer.parseInt(dims[1]);

            // Line 2 – number of drones
            int numDrones = Integer.parseInt(input.readLine().trim());

            // One line per drone
            for (int i = 0; i < numDrones; i++) {
                String line = input.readLine();
                if (line == null) return false;
                Drone drone = parseDroneLine(line.trim());
                if (drone == null) return false;
                drones.add(drone);
            }

            System.out.println("Configuration reçue : carte " + mapWidth + "x" + mapHeight
                    + ", " + numDrones + " drone(s)");
            return true;

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.err.println("Erreur de parsing : " + e.getMessage());
            return false;
        }
    }

    /**
      Parse a single drone line: "X Y ORIENTATION COMMANDS"
     */
    private Drone parseDroneLine(String line) {
        try {
            String[] parts = line.split("\\s+");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            char orientation = parts[2].charAt(0);
            String commands  = parts[3];
            return new Drone(x, y, orientation, commands);
        } catch (Exception e) {
            System.err.println("Ligne drone invalide : \"" + line + "\"");
            return null;
        }
    }

    // validateData

    /**
     Check that map dimensions are positive and all drone positions are within bounds.
     
     @return true if data is valid
     */
    public boolean validateData() {
        if (mapWidth <= 0 || mapHeight <= 0) {
            System.err.println("Dimensions de carte invalides : " + mapWidth + "x" + mapHeight);
            return false;
        }
        if (drones == null || drones.isEmpty()) {
            System.err.println("Aucun drone reçu.");
            return false;
        }
        for (int i = 0; i < drones.size(); i++) {
            Drone d = drones.get(i);
            if (d.getX() < 0 || d.getX() >= mapWidth ||
                    d.getY() < 0 || d.getY() >= mapHeight) {
                System.err.println("Drone " + i + " hors limites : ("
                        + d.getX() + "," + d.getY() + ")");
                return false;
            }
            char o = d.getOrientation();
            if (o != 'N' && o != 'S' && o != 'E' && o != 'W') {
                System.err.println("Orientation invalide pour le drone " + i + " : " + o);
                return false;
            }
        }
        System.out.println("Validation OK.");
        return true;
    }

    // executeSimulation  (concurrent, reuses DroneWorker / DisplayWorker)

    /**
      Run the full concurrent simulation (same logic as Version 2).
     */
    private void executeSimulation() throws InterruptedException {
        System.out.println("Démarrage de la simulation concurrente...");

        allCompleted = new boolean[drones.size()];

        // Start display thread
        DisplayWorker displayWorker = new DisplayWorker(
                map, drones, displayLock, displayCondition, allCompleted, drones.size()
        );
        displayWorker.start();
        Thread.sleep(100);

        // Start one DroneWorker per drone
        List<DroneWorker> workers = new ArrayList<>();
        for (int i = 0; i < drones.size(); i++) {
            DroneWorker w = new DroneWorker(
                    drones.get(i), map, i,
                    mapLock, displayLock, displayCondition,
                    allCompleted, drones.size()
            );
            workers.add(w);
            w.start();
            Thread.sleep(50);
        }

        // Wait for all drone threads
        for (DroneWorker w : workers) {
            w.join();
        }

        Thread.sleep(1000);
        displayWorker.stopDisplay();
        displayWorker.join();

        System.out.println("Simulation terminée.");
    }

    // sendResults

    /**
      Send final drone positions to the client using the agreed protocol:
        SUCCESS
        X Y ORIENTATION   (one line per drone)
     */
    private void sendResults(PrintWriter output) {
        output.println("SUCCESS");
        for (Drone drone : drones) {
            output.println(drone.getX() + " " + drone.getY() + " " + drone.getOrientation());
        }
        output.flush();
        System.out.println("Résultats envoyés au client.");
    }

    // run  (Runnable entry point)

    @Override
    public void run() {
        try (
                BufferedReader input  = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter    output = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream()), true)
        ) {
            handleClientConnection(input, output);

        } catch (IOException e) {
            System.err.println("Erreur I/O avec le client : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Handler interrompu : " + e.getMessage());
        } finally {
            try { socket.close(); }
            catch (IOException ignored) {}
            System.out.println("Connexion client fermée.");
        }
    }
}