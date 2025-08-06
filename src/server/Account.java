package server;



import java.io.Serializable;

import java.util.ArrayList;

import java.util.List;



// Represents a user account entity stored on the server.

public class Account implements Serializable {

    private String username;

    private int authToken;

    private List<Message> messageBox;



    // Constructs an Account with the provided username, authentication token, and message box.



    public Account(String username, int authToken, List<Message> messageBox) {

        validateUsername(username);

        this.username = username;

        this.authToken = authToken;

        this.messageBox = (messageBox != null) ? new ArrayList<>(messageBox) : new ArrayList<>();

    }



    // Constructs an Account with the provided username and authentication token.



    public Account(String username, int authToken) {

        validateUsername(username);

        this.username = username;

        this.authToken = authToken;

        this.messageBox = new ArrayList<>();

    }



    // Validates the username to ensure it is not null and consists only of valid characters.



    private void validateUsername(String username) {

        if (username == null || !username.matches("(\\p{IsAlphabetic}|[0-9]|_)+")) {

            throw new IllegalArgumentException("Invalid username.");

        }

    }



    public String getUsername() {

        return username;

    }



    public int getAuthToken() {

        return authToken;

    }



    // Gets an array of message copies from the user's message box.



    public synchronized Message[] getMessageBoxContents() {

        return messageBox.stream().map(Message::new).toArray(Message[]::new);

    }



    // Adds a new message to the user's message box.



    public synchronized void addMessageInMessageBox(String senderUsername, String messageBody) {

        messageBox.add(new Message(false, senderUsername, this.username, messageBody));

    }



    // Reads a message from the user's message box based on the message ID.Marks the message as read if found.



    public synchronized String readMessage(int messageId) {

        Message targetMessage = findMessageById(messageId);

        if (targetMessage == null) {

            return "Message ID does not exist";

        } else {

            targetMessage.setRead(true);

            return String.format("(%s) %s", targetMessage.getSender(), targetMessage.getBody());

        }

    }



    // Deletes a message from the user's message box based on the message ID.



    public synchronized String deleteMessage(int messageId) {

        Message targetMessage = findMessageById(messageId);

        if (targetMessage != null) {

            messageBox.remove(targetMessage);

            return "OK";

        }

        return "Message does not exist";

    }



    // Finds a message in the user's message box based on the message ID.



    private Message findMessageById(int messageId) {

        return messageBox.stream()

                .filter(m -> m.getId() == messageId)

                .findFirst()

                .orElse(null);

    }

}

