package client;

import common.ClientRequests;
import common.InvalidAuth;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MessagingClient {

    // Constant for correct usage message
    private static final String CORRECT_USAGE = "Correct usage: java client <ip> <port number> <FN_ID> <args>";

    public static void main(String[] args) {
        // Check if the correct number of arguments is provided
        if (args.length < 3) {
            printErrorAndExit("Invalid use of arguments.", CORRECT_USAGE);
        }

        // Extract host and port information from command line arguments
        String host = args[0];
        int portNumber = stringToIntWithErrorHandling(args[1], "Invalid port argument.", CORRECT_USAGE);

        try {
            // Connect to the RMI registry
            Registry rmiRegistry = LocateRegistry.getRegistry(host, portNumber);
            ClientRequests queriesToServer = (ClientRequests) rmiRegistry.lookup("client_query_point");

            // Extract function ID from command line arguments
            int functionId = stringToIntWithErrorHandling(args[2], "Invalid function id argument.", CORRECT_USAGE);

            // Handle different functions based on the function ID
            switch (functionId) {
                case 1:
                    handleCreateAccount(args, queriesToServer);
                    break;
                case 2:
                    handleShowAccounts(args, queriesToServer);
                    break;
                case 3:
                    handleSendMessage(args, queriesToServer);
                    break;
                case 4:
                    handleShowInbox(args, queriesToServer);
                    break;
                case 5:
                    handleReadMessage(args, queriesToServer);
                    break;
                case 6:
                    handleDeleteMessage(args, queriesToServer);
                    break;
                default:
                    printErrorAndExit("Given function id argument cannot be matched to implemented function.", CORRECT_USAGE);
            }
        } catch (RemoteException | NotBoundException e) {
            // Handle communication errors with the server
            printErrorAndExit("A communication error with the server has occurred: " + e.getMessage());
        }
    }

    // Method to handle the create account function
    private static void handleCreateAccount(String[] args, ClientRequests queriesToServer) {
        if (args.length < 4) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid argument number.", "Correct usage of create account function: java client <ip> <port number> 1 <username>");
        }

        // Extract username from command line arguments
        String username = args[3];
        try {
            // Call the server to create an account
            System.out.println(queriesToServer.createAccount(username));
        } catch (RemoteException e) {
            // Handle communication errors with the server
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to handle the show accounts function
    private static void handleShowAccounts(String[] args, ClientRequests queriesToServer) {
        // Usage message for the show accounts function
        String case2CorrectUsage = "Correct usage of show accounts function: java client <ip> <port number> 2 <authToken>";
        if (args.length < 4) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid argument number.", case2CorrectUsage);
        }

        // Extract authToken from command line arguments
        int authToken = stringToIntWithErrorHandling(args[3], "Invalid authToken argument.", case2CorrectUsage);

        try {
            // Call the server to show accounts
            String[] accounts = queriesToServer.showAccounts(authToken);
            for (int i = 0; i < accounts.length; i++) {
                System.out.printf("%d. %s%n", i + 1, accounts[i]);
            }
        } catch (RemoteException | InvalidAuth e) {
            // Handle communication errors with the server or invalid auth token
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to handle the send message function
    private static void handleSendMessage(String[] args, ClientRequests queriesToServer) {
        // Usage message for the send message function
        String case3CorrectUsage = "Correct usage of send message function: " +
                "java client <ip> <port number> 3 <authToken> <recipient> <message_body>";
        if (args.length < 6) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid argument number.", case3CorrectUsage);
        }

        // Extract authToken, recipient, and message body from command line arguments
        int authToken = stringToIntWithErrorHandling(args[3], "Invalid authToken argument.", case3CorrectUsage);
        String recipient = args[4];
        String messageBody = args[5];

        try {
            // Call the server to send a message
            System.out.println(queriesToServer.sendMessage(authToken, recipient, messageBody));
        } catch (RemoteException | InvalidAuth e) {
            // Handle communication errors with the server or invalid auth token
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to handle the show inbox function
    private static void handleShowInbox(String[] args, ClientRequests queriesToServer) {
        // Usage message for the show inbox function
        String case4CorrectUsage = "Correct usage of show inbox function: java client <ip> <port number> 4 <authToken>";
        if (args.length < 4) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid number of arguments.", case4CorrectUsage);
        }

        // Extract authToken from command line arguments
        int authToken = stringToIntWithErrorHandling(args[3], "Invalid authToken argument.", case4CorrectUsage);

        try {
            // Call the server to show the inbox
            String[] inbox = queriesToServer.showInbox(authToken);

            for (String s : inbox) {
                System.out.println(s);
            }
        } catch (RemoteException | InvalidAuth e) {
            // Handle communication errors with the server or invalid auth token
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to handle the read message function
    private static void handleReadMessage(String[] args, ClientRequests queriesToServer) {
        // Usage message for the read message function
        String case5CorrectUsage = "Correct usage of read message function: " +
                "java client <ip> <port number> 5 <authToken> <message_id>";
        if (args.length < 5) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid argument number.", case5CorrectUsage);
        }

        // Extract authToken and message ID from command line arguments
        int authToken = stringToIntWithErrorHandling(args[3], "Invalid authToken argument.", case5CorrectUsage);
        int messageId = stringToIntWithErrorHandling(args[4], "Invalid message id argument.", case5CorrectUsage);

        try {
            // Call the server to read a message
            System.out.println(queriesToServer.readMessage(authToken, messageId));
        } catch (RemoteException | InvalidAuth e) {
            // Handle communication errors with the server or invalid auth token
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to handle the delete message function
    private static void handleDeleteMessage(String[] args, ClientRequests queriesToServer) {
        // Usage message for the delete message function
        String case6CorrectUsage = "Correct usage of delete message function: " +
                "java client <ip> <port number> 6 <authToken> <message_id>";
        if (args.length < 5) {
            // Display an error if the correct number of arguments is not provided
            printErrorAndExit("Invalid argument number.", case6CorrectUsage);
        }

        // Extract authToken and message ID from command line arguments
        int authToken = stringToIntWithErrorHandling(args[3], "Invalid authToken argument.", case6CorrectUsage);
        int messageId = stringToIntWithErrorHandling(args[4], "Invalid message id argument.", case6CorrectUsage);

        try {
            // Call the server to delete a message
            System.out.println(queriesToServer.deleteMessage(authToken, messageId));
        } catch (RemoteException | InvalidAuth e) {
            // Handle communication errors with the server or invalid auth token
            printErrorAndExit("Error communicating with the server: " + e.getMessage());
        }
    }

    // Method to print error messages and exit the program
    private static void printErrorAndExit(String... messages) {
        StringBuilder errorMessage = new StringBuilder();
        for (String message : messages) {
            errorMessage.append(message).append("\n");
        }
        System.out.println(errorMessage.toString().trim());
        System.exit(1);
    }

    // Method to convert a string to an integer with error handling
    private static int stringToIntWithErrorHandling(String number, String errorMessage, String correctUsageMessage) {
        int trueNumber = 0;
        try {
            trueNumber = Integer.parseInt(number);
        } catch (NumberFormatException e) {
            // Display an error if the conversion fails
            printErrorAndExit(errorMessage, correctUsageMessage);
        }
        return trueNumber;
    }
}
