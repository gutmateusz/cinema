package pl.gut.mateusz.exception;

public class NotValidAddressException extends RuntimeException {
    public NotValidAddressException(String message) {
        super(message);
    }
}
