package org.example.communicante;


import org.example.basic.Drone;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
  FileConfigurationProvider - Reads drone configuration from a text file.
 
  Expected file format:
    WIDTH HEIGHT
    NUM_DRONES          ← optional; if absent the reader reads until EOF
    X Y ORIENTATION COMMANDS
    ...
 
 Example (drones.txt):
    20 20
    2
   0 5 N LMLMLMLMM
   5 0 S MMRMMRMRRM
 */
public class FileConfigurationProvider implements ConfigurationProvider {

    private int mapWidth;
    private int mapHeight;
    private List<Drone> drones = new ArrayList<>();

    // Constructor

    public FileConfigurationProvider(String filename) throws IOException {
        readFromFile(filename);
    }

    // readFromFile

    /**
      Open the file and delegate to the parse methods.
     */
    public void readFromFile(String filename) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            parseMapDimensions(br);
            parseDroneData(br);
        }
        System.out.println("Configuration chargée depuis \"" + filename + "\" : "
                + mapWidth + "x" + mapHeight + ", " + drones.size() + " drone(s).");
    }

    // parse methods

    /**
      Read the first line and extract map width and height.
     */
    private void parseMapDimensions(BufferedReader br) throws IOException {
        String line = br.readLine();
        if (line == null) throw new IOException("Fichier vide.");
        String[] parts = line.trim().split("\\s+");
        if (parts.length < 2) throw new IOException("Ligne de dimensions invalide : " + line);
        mapWidth  = Integer.parseInt(parts[0]);
        mapHeight = Integer.parseInt(parts[1]);
    }

    /**
      Read the optional drone-count line, then one line per drone.
      Supports files with OR without the explicit drone count.
     */
    private void parseDroneData(BufferedReader br) throws IOException {
        drones.clear();
        String firstLine = br.readLine();
        if (firstLine == null) return;

        firstLine = firstLine.trim();

        // Determine whether this line is a count or the first drone line
        String[] firstParts = firstLine.split("\\s+");
        boolean hasCount = firstParts.length == 1;

        int count = -1; // -1 = read until EOF
        String pendingDroneLine = null;

        if (hasCount) {
            count = Integer.parseInt(firstParts[0]);
        } else {
            pendingDroneLine = firstLine; // it's already a drone line
        }

        // Parse the pending drone line (when there was no count line)
        if (pendingDroneLine != null) {
            Drone d = parseSingleDrone(pendingDroneLine);
            if (d != null) drones.add(d);
        }

        // Read remaining drone lines
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            Drone d = parseSingleDrone(line);
            if (d != null) drones.add(d);
            if (count > 0 && drones.size() >= count) break;
        }
    }

    /**
      Parse a single drone line: "X Y ORIENTATION COMMANDS"
     */
    private Drone parseSingleDrone(String line) {
        try {
            String[] p = line.split("\\s+");
            int x            = Integer.parseInt(p[0]);
            int y            = Integer.parseInt(p[1]);
            char orientation = p[2].charAt(0);
            String commands  = p[3];
            return new Drone(x, y, orientation, commands);
        } catch (Exception e) {
            System.err.println("Ligne drone ignorée (format invalide) : \"" + line + "\"");
            return null;
        }
    }

    // ConfigurationProvider interface

    @Override
    public int getMapWidth() { return mapWidth; }

    @Override
    public int getMapHeight() { return mapHeight; }

    @Override
    public List<Drone> getDrones() { return new ArrayList<>(drones); }

    @Override
    public String getDroneCommands(int index) {
        if (index < 0 || index >= drones.size()) return "";
        return drones.get(index).getCommands();
    }
}