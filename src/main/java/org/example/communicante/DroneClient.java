package org.example.communicante;


import org.example.basic.Drone;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

/**
  DroneClient - Connects to DroneServer, sends configuration, receives results.
 
  Usage:
    java DroneClient [host] [port] [configFile]
    Defaults: localhost  5000  drones.txt
 */
public class DroneClient {

    private static final String DEFAULT_HOST = "localhost";
    private static final int    DEFAULT_PORT = 5000;
    private static final int    TIMEOUT_MS   = 30_000;  // 30 s read timeout

    private String host;
    private int port;
    private Socket socket;
    private BufferedReader serverInput;
    private PrintWriter    serverOutput;

    private ConfigurationProvider config;

    // Final positions received from server
    private List<int[]>  finalPositions    = new ArrayList<>(); // [x, y]
    private List<Character> finalOrientations = new ArrayList<>();

    // Constructor

    public DroneClient(String host, int port, ConfigurationProvider config) {
        this.host   = host;
        this.port   = port;
        this.config = config;
    }

    // connectToServer

    /**
      Open a TCP connection to the server and prepare the I/O streams.
     */
    public void connectToServer(String host, int port) throws IOException {
        socket = new Socket(host, port);
        socket.setSoTimeout(TIMEOUT_MS);

        serverInput  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        serverOutput = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

        System.out.println("Connecté au serveur " + host + ":" + port);
    }

    // sendConfiguration

    /**
      Send the map dimensions and the drone count to the server.
     
      Protocol lines sent:
        "WIDTH HEIGHT"
        "NUM_DRONES"
     */
    public void sendConfiguration() {
        String dimLine = config.getMapWidth() + " " + config.getMapHeight();
        serverOutput.println(dimLine);

        serverOutput.println(config.getDrones().size());

        System.out.println("Configuration envoyée : " + dimLine
                + ", " + config.getDrones().size() + " drone(s)");
    }

    // sendDroneData

    /**
      Send one line per drone:  "X Y ORIENTATION COMMANDS"
     */
    public void sendDroneData() {
        List<Drone> drones = config.getDrones();
        for (int i = 0; i < drones.size(); i++) {
            Drone d = drones.get(i);
            String line = d.getX() + " " + d.getY() + " "
                    + d.getOrientation() + " "
                    + config.getDroneCommands(i);
            serverOutput.println(line);
            System.out.println("Drone " + i + " envoyé : " + line);
        }
        serverOutput.flush();
    }

    // receiveResults

    /**
      Read the server response:
        "SUCCESS"  or  "ERROR: ..."
        then one "X Y ORIENTATION" line per drone.
     
      @return true on SUCCESS
     */
    public boolean receiveResults() throws IOException {
        String status = serverInput.readLine();
        if (status == null) {
            System.err.println("Connexion fermée par le serveur avant résultats.");
            return false;
        }

        if (!status.startsWith("SUCCESS")) {
            System.err.println("Erreur du serveur : " + status);
            return false;
        }

        System.out.println("Statut : " + status);

        List<Drone> drones = config.getDrones();
        for (int i = 0; i < drones.size(); i++) {
            String line = serverInput.readLine();
            if (line == null) {
                System.err.println("Réponse incomplète du serveur.");
                return false;
            }
            String[] parts = line.trim().split("\\s+");
            finalPositions.add(new int[]{ Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]) });
            finalOrientations.add(parts[2].charAt(0));
        }
        return true;
    }

    // displayResults

    /**
      Print the final positions received from the server.
     */
    public void displayResults() {
        System.out.println("\n========================================");
        System.out.println("     Résultats de la Simulation");
        System.out.println("========================================");
        for (int i = 0; i < finalPositions.size(); i++) {
            int[] pos = finalPositions.get(i);
            char  ori = finalOrientations.get(i);
            System.out.println("Drone " + i + " : " + pos[0] + " " + pos[1] + " " + ori);
        }
        System.out.println("========================================\n");
    }

    // -------------------------------------------------------------------------
    // main
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        String host       = DEFAULT_HOST;
        int    port       = DEFAULT_PORT;
        String configFile = "drones.txt";

        if (args.length > 0) host       = args[0];
        if (args.length > 1) { try { port = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {} }
        if (args.length > 2) configFile = args[2];

        System.out.println("======================================");
        System.out.println("  Simulateur de Flotte de Drones");
        System.out.println("    Version Communicante - Client");
        System.out.println("======================================\n");

        try {
            // Load configuration from file
            ConfigurationProvider config = new FileConfigurationProvider(configFile);

            DroneClient client = new DroneClient(host, port, config);

            // 1. Connect
            client.connectToServer(host, port);

            // 2. Send map + drone count
            client.sendConfiguration();

            // 3. Send individual drone data
            client.sendDroneData();

            // 4. Wait for and read results
            boolean success = client.receiveResults();

            // 5. Display
            if (success) {
                client.displayResults();
            } else {
                System.err.println("La simulation a échoué côté serveur.");
            }

        } catch (SocketTimeoutException e) {
            System.err.println("Timeout : le serveur n'a pas répondu dans les délais.");
        } catch (IOException e) {
            System.err.println("Erreur réseau : " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("Client terminé.");
        }
    }
}