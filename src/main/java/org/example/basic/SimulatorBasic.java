package org.example.basic;

import java.io.IOException;
import java.util.List;

 //SimulatorBasic - Main class for sequential simulation

public class SimulatorBasic {
    private Map map;
    private List<Drone> drones;
    private String configFile;

    public SimulatorBasic(String configFile) {
        this.configFile = configFile;
    }


    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("  Simulateur de Flotte de Drones");
        System.out.println("      Version Séquentielle");
        System.out.println("======================================\n");

        String filename = "drones.txt";
        if (args.length > 0) {
            filename = args[0];
        }

        try {
            SimulatorBasic simulator = new SimulatorBasic(filename);
            simulator.initializeSimulation();
            simulator.executeSimulation();
            simulator.displayResults();

        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }

    /**
     * Initialize the simulation (read config, create map, add obstacles)
     */
    public void initializeSimulation() throws IOException {
        System.out.println("Initialisation de la simulation...\n");

        // Read configuration file
        FileReader reader = new FileReader();
        reader.readConfiguration(configFile);

        drones = reader.getDrones();
        int width = reader.getMapWidth();
        int height = reader.getMapHeight();

        System.out.println("Configuration:");
        System.out.println("- Carte: " + width + " x " + height);
        System.out.println("- Nombre de drones: " + drones.size());
        System.out.println();

        // Create map
        map = new Map(width, height);

        // Place drones on map
        for (Drone drone : drones) {
            map.placeDrone(drone);
        }

        // Add obstacles
        map.addObstacles(drones);

        // Display initial state
        System.out.println("Hauteur carte : " + height + " lageur carte : " + width);
        for (int i = 0; i < drones.size(); i++) {
            Drone drone = drones.get(i);
            System.out.println("position drone " + i + " : " + drone.getPosition());
            System.out.println("Commande : " + drone.getCommands());
        }
        System.out.println("====================");
        map.displayMap(drones);
        System.out.println("====================\n");
    }

    /**
     * Execute the simulation (move drones sequentially)
     */
    public void executeSimulation() {
        System.out.println("Résultats du Simulateur Basique");
        System.out.println("================================\n");

        // Execute each drone sequentially
        for (int i = 0; i < drones.size(); i++) {
            Drone drone = drones.get(i);

            System.out.println("Drone " + i + " : Position initiale : " +
                    drone.getPosition() + " | Commandes : " +
                    drone.getCommands());
            System.out.println("===========================================");

            // Execute each command
            for (char command : drone.getCommands().toCharArray()) {
                drone.move(command, map);
                System.out.println("Position du drone " + i + " : " +
                        drone.getPosition());
            }
            System.out.println();
        }
    }

    /**
     * Display final results
     */
    public void displayResults() {
        System.out.println("Positions finales des drones:");
        for (int i = 0; i < drones.size(); i++) {
            System.out.println("Drone " + i + " : " + drones.get(i).getPosition());
        }
        System.out.println();

        // Display final map
        System.out.println("Carte finale:");
        System.out.println("====================");
        map.displayMap(drones);
        System.out.println("====================");
    }
}