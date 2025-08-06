package server;

import java.io.Serializable;

public class Message implements Serializable {
    private static int idCounter = -1;
    private boolean isRead;
    private String sender;
    private String receiver;
    private String body;
    private int id;

    // Constructs a Message object with the specified parameters.
    public Message(boolean isRead, String sender, String receiver, String body) {
        id = ++idCounter;

        this.isRead = isRead;

        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Sender and receiver must not be null.");
        }
        this.sender = sender;
        this.receiver = receiver;
        this.body = body;
    }

    // Copy constructor for Message objects.

    public Message(Message m) {
        if (m == null) {
            throw new IllegalArgumentException("Message must be non-null.");
        }

        this.id = m.id;
        this.isRead = m.isRead;
        this.sender = m.sender;
        this.receiver = m.receiver;
        this.body = m.body;
    }

    public boolean isRead() {
        return isRead;
    }

    public String getSender() {
        return sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getBody() {
        return body;
    }

    public int getId() {
        return id;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
