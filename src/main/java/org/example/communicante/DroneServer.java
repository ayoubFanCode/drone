package org.example.communicante;


import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
  DroneServer - Listens for client connections and launches a handler per client.
 */
public class DroneServer {

    private static final int DEFAULT_PORT = 5000;
    private ServerSocket serverSocket;

    // startServer

    /**
      Open the ServerSocket on the given port.
     */
    public void startServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("======================================");
        System.out.println("  Simulateur de Flotte de Drones");
        System.out.println("      Version Communicante - Serveur");
        System.out.println("======================================");
        System.out.println("Serveur démarré sur le port " + port);
    }

    // listenForConnections

    /**
      Block in an accept-loop; for each incoming client, spawn a handler thread.
     */
    public void listenForConnections() throws IOException {
        System.out.println("En attente de connexions clients...\n");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connecté : " + clientSocket.getInetAddress());

            ServerConnectionHandler handler = new ServerConnectionHandler(clientSocket);
            new Thread(handler).start();
        }
    }

    // receiveConfiguration  (delegate — real work is in ServerConnectionHandler)

    /**
      Entry point for receiving configuration from a connected socket.
      Delegates to ServerConnectionHandler for the actual I/O.
     */
    public void receiveConfiguration(Socket socket) {
        ServerConnectionHandler handler = new ServerConnectionHandler(socket);
        new Thread(handler).start();
    }

    // executeSimulation  (delegate — called from ServerConnectionHandler)

    /**
      Trigger the concurrent simulation via ServerConnectionHandler.
      This method exists as a named entry point as required by the architecture.
     */
    public void executeSimulation() {
        // Actual execution is driven inside ServerConnectionHandler.run()
        System.out.println("Lancement de la simulation concurrente...");
    }

    // sendResults  (delegate — called from ServerConnectionHandler)

    /**
      Named entry point; real sending is done inside ServerConnectionHandler.
     */
    public void sendResults() {
        System.out.println("Envoi des résultats au client...");
    }

    // run

    /**
      Full server lifecycle: start → listen.
     */
    public void run() throws IOException {
        startServer(DEFAULT_PORT);
        listenForConnections();   // blocks forever
    }

    // main

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); }
            catch (NumberFormatException e) {
                System.err.println("Port invalide, utilisation du port par défaut : " + DEFAULT_PORT);
            }
        }

        DroneServer server = new DroneServer();
        try {
            server.startServer(port);
            server.listenForConnections();
        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}