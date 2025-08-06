package common;

/**
 * Indicates that a given token is invalid, meaning it does not correspond to a registered user.
 */
public class InvalidAuth extends Exception {

    /**
     * Default constructor for the class.
     * Sets the corresponding message as the Exception message.
     */
    public InvalidAuth(){
        super("Invalid Authentication Token");
    }
}
