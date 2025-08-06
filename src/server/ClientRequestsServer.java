package server;



import common.ClientRequests;

import common.InvalidAuth;



import java.rmi.RemoteException;

import java.rmi.server.UnicastRemoteObject;

import java.util.*;



public class ClientRequestsServer extends UnicastRemoteObject implements ClientRequests {

    private final List<Account> userAccounts;

    private final Map<Integer, Integer> userAuthTokenToAccount;

    private final Map<String, Integer> usernameToAccount;

    private final Random randomGenerator;



    protected ClientRequestsServer() throws RemoteException {

        super();

        userAccounts = new ArrayList<>();

        userAuthTokenToAccount = new HashMap<>();

        usernameToAccount = new HashMap<>();

        randomGenerator = new Random();

    }



    // Method to generate a unique authentication token

    private int generateUniqueAuthToken() {

        int tempNumber;



        synchronized (this) {

            do {

                tempNumber = randomGenerator.nextInt();

                tempNumber = Math.abs(tempNumber);

            } while (userAuthTokenToAccount.containsKey(tempNumber));

        }



        return tempNumber;

    }



    // Method to get a valid user account based on authentication token

    private Account getValidUser(int authToken) {

        synchronized (this) {

            Integer userIndex = userAuthTokenToAccount.getOrDefault(authToken, null);
            return (userIndex != null) ? userAccounts.get(userIndex) : null;


        }

    }



    // Method to check the validity of an authentication token

    private boolean isTokenValid(int authToken) {

        synchronized (this) {

            return userAuthTokenToAccount.containsKey(authToken);

        }

    }



    // Method to create a new user account

    @Override

    public String createAccount(String username) throws RemoteException {

        if (username == null || !username.matches("[\\p{Alnum}_]+")) {

            return "Invalid Username";

        }



        synchronized (this) {

            if (usernameToAccount.containsKey(username)) {

                return "Sorry, the user already exists";

            }



            int newAuthToken = generateUniqueAuthToken();

            Account newAccount = new Account(username, newAuthToken, new ArrayList<>());

            int newAccountPlace = userAccounts.size();



            userAccounts.add(newAccount);

            userAuthTokenToAccount.put(newAuthToken, newAccountPlace);

            usernameToAccount.put(username, newAccountPlace);



            return String.valueOf(newAuthToken);

        }

    }



    // Method to retrieve a list of all user accounts

    @Override

    public String[] showAccounts(int authToken) throws RemoteException, InvalidAuth {

        if (!isTokenValid(authToken)) {

            throw new InvalidAuth();

        }



        synchronized (this) {

            return usernameToAccount.keySet().toArray(new String[0]);

        }

    }



    // Method to send a message to another user

    @Override

    public String sendMessage(int authToken, String recipient, String messageBody) throws RemoteException, InvalidAuth {

        if (!isTokenValid(authToken)) {

            throw new InvalidAuth();

        }



        Account thisUser = getValidUser(authToken);

        Account recipientAccount;



        synchronized (this) {

            Integer accountPosition = usernameToAccount.get(recipient);

            recipientAccount = (accountPosition != null) ? userAccounts.get(accountPosition) : null;

        }



        if (recipientAccount == null) {

            return "User does not exist";

        }



        recipientAccount.addMessageInMessageBox(thisUser.getUsername(), messageBody);



        return "OK";

    }



    // Method to retrieve a list of messages in the user's inbox

    @Override

    public String[] showInbox(int authToken) throws RemoteException, InvalidAuth {

        if (!isTokenValid(authToken)) {

            throw new InvalidAuth();

        }



        Account thisUser = getValidUser(authToken);

        List<String> queryResults = new ArrayList<>();



        for (Message m : thisUser.getMessageBoxContents()) {

            queryResults.add(String.format("%d. from: %s%s", m.getId(), m.getSender(), m.isRead() ? "" : "*"));

        }



        return queryResults.toArray(new String[0]);

    }



    // Method to read a specific message in the user's inbox

    @Override

    public String readMessage(int authToken, int messageId) throws RemoteException, InvalidAuth {

        if (!isTokenValid(authToken)) {

            throw new InvalidAuth();

        }



        return getValidUser(authToken).readMessage(messageId);

    }



    // Method to delete a specific message from the user's inbox

    @Override

    public String deleteMessage(int authToken, int messageId) throws RemoteException, InvalidAuth {

        if (!isTokenValid(authToken)) {

            throw new InvalidAuth();

        }



        return getValidUser(authToken).deleteMessage(messageId);

    }

}

