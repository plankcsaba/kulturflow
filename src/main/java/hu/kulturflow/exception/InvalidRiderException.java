package hu.kulturflow.exception;

public class InvalidRiderException extends RuntimeException {
    public InvalidRiderException(String message) {
        super(message);
    }
}