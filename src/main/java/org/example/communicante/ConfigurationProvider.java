package org.example.communicante;


import org.example.basic.Drone;

import java.util.List;

/**
  ConfigurationProvider - Interface that abstracts where drone configuration
  comes from (file, network, hard-coded test data, etc.).
 */
public interface ConfigurationProvider {

    /** @return width of the map */
    int getMapWidth();

    /** @return height of the map */
    int getMapHeight();

    /** @return list of drones with their initial positions and orientations */
    List<Drone> getDrones();

    /**
      @param droneIndex index of the drone
      @return command string for that drone (e.g. "LMLMLMM")
     */
    String getDroneCommands(int droneIndex);
}