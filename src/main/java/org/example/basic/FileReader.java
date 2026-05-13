package org.example.basic;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class FileReader {
    private int mapWidth;
    private int mapHeight;
    private List<Drone> drones;

    public FileReader() {
        drones = new ArrayList<>();
    }


      //Read complete configuration from file

    public void readConfiguration(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new java.io.FileReader(filename))) {

            // Parse map dimensions
            parseMapDimensions(reader);

            // Parse drone data
            parseDroneData(reader);
        }
    }

    // Parse map dimensions from first line
    private void parseMapDimensions(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null) {
            throw new IOException("Fichier vide");
        }

        String[] parts = line.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IOException("Format invalide pour les dimensions");
        }

        mapWidth = Integer.parseInt(parts[0]);
        mapHeight = Integer.parseInt(parts[1]);
    }


     //Parse drone data from remaining lines
    private void parseDroneData(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            if (parts.length != 4) {
                throw new IOException("Format invalide pour drone: " + line);
            }

            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            char orientation = parts[2].charAt(0);
            String commands = parts[3];

            Drone drone = new Drone(x, y, orientation, commands);
            drones.add(drone);
        }
    }

    // Getters
    public int getMapWidth() {
        return mapWidth;
    }

    public int getMapHeight() {
        return mapHeight;
    }

    public List<Drone> getDrones() {
        return drones;
    }
}
