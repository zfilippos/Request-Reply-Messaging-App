package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Describes client requests to a server using RMI.
 */
public interface ClientRequests extends Remote {

    public String createAccount(String username) throws RemoteException;

    public String[] showAccounts(int authToken) throws RemoteException, InvalidAuth;

    public String sendMessage(int authToken, String recipient, String messageBody) throws RemoteException, InvalidAuth;

    public String[] showInbox(int authToken) throws RemoteException, InvalidAuth;

    public String readMessage(int authToken, int messageId) throws RemoteException, InvalidAuth;

    public String deleteMessage(int authToken, int messageId) throws RemoteException, InvalidAuth;
}
