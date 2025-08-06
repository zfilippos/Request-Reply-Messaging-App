package server;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MessagingServer {
    public static void main(String[] args) {
        startServer(args);
    }

    private static void startServer(String[] args) {
        try {
            int portNumber = parsePortArgument(args);

            ClientRequestsServer ClientRequests = new ClientRequestsServer();

            Registry rmiRegistry = LocateRegistry.createRegistry(portNumber);

            bindClientRequestsToRegistry(rmiRegistry, ClientRequests);

            System.out.println("Messaging Server is running on port " + portNumber);
        } catch (RemoteException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static int parsePortArgument(String[] args) {
        if (args.length < 1) {
            throw new IllegalArgumentException("No port argument provided.");
        }

        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port number argument.");
        }
    }

    private static void bindClientRequestsToRegistry(Registry rmiRegistry, ClientRequestsServer ClientRequests)
            throws RemoteException {
        rmiRegistry.rebind("client_query_point", ClientRequests);
    }
}
