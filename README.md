# Drone Fleet Simulator
# By STIFI Saîda And MOUHIB Ayoub

A multi-version Java simulator for a fleet of drones navigating a map with obstacles. This project demonstrates sequential programming, multi-threading (concurrency), and networked communication (Client-Server).

## Table of Contents
- [Prerequisites](#prerequisites)
- [Compilation](#compilation)
- [Execution](#execution)
- [Simulation Modes](#simulation-modes)
- [Configuration File Format](#configuration-file-format)
- [Project Architecture](#project-architecture)

## Prerequisites
- Java 25 or higher
- Maven 3.x

## Compilation
To compile the project, use Maven from the root directory:
```bash
mvn compile
```

## Execution
The project features a central menu to launch any of the simulation modes. Run it using:
```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## Simulation Modes

### 1. Basic Mode (Sequential)
- **Class**: `org.example.basic.SimulatorBasic`
- **Behavior**: Drones are processed one by one. The simulation moves the first drone through all its commands before starting the next one.
- **Input**: Reads from `drones.txt` by default.

### 2. Concurrent Mode (Threads)
- **Class**: `org.example.concurrente.SimulatorConcurrent`
- **Behavior**: Each drone runs in its own thread (`DroneWorker`). A separate `DisplayWorker` thread manages real-time visualization of the map.
- **Synchronization**: Uses `ReentrantLock` and `Condition` to ensure thread safety when accessing the shared map and to synchronize display updates.

### 3. Server Mode (Network)
- **Class**: `org.example.communicante.DroneServer`
- **Behavior**: Starts a TCP server on port 5000. It waits for client connections and spawns a handler thread for each client to perform a concurrent simulation based on the received data.

### 4. Client Mode (Network)
- **Class**: `org.example.communicante.DroneClient`
- **Behavior**: Connects to the Server, sends the local configuration (`drones.txt`), and waits for the server to return the final positions of the drones.

## Configuration File Format (`drones.txt`)
The simulation configuration is read from a text file with the following format:
```text
WIDTH HEIGHT
[NUM_DRONES] (optional)
X Y ORIENTATION COMMANDS
...
```
- **Orientation**: N (North), S (South), E (East), W (West).
- **Commands**: L (Turn Left), R (Turn Right), M (Move Forward).

**Example**:
```text
20 20
2
0 5 N LMLMLMLMM
5 0 S MMRMMRMRRM
```

## Project Architecture
- `org.example.basic`: Core logic for drones, map, and sequential simulation.
- `org.example.concurrente`: Multi-threading implementation using workers and locks.
- `org.example.communicante`: Networked implementation with TCP sockets and Client/Server architecture.
- `org.example.Main`: Interactive menu entry point.
