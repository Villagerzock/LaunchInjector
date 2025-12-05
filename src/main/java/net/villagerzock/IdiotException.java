package net.villagerzock;

public class IdiotException extends RuntimeException {
    public IdiotException(Throwable exception) {
        super("You idiot, didn't you read the Docs?\n", exception);
    }
    public IdiotException(String message) {
        super("You idiot, didn't you read the Docs?\n" + message);
    }
}
