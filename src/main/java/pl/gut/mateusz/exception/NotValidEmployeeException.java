package pl.gut.mateusz.exception;

public class NotValidEmployeeException extends RuntimeException {
    public NotValidEmployeeException(String message) {
        super(message);
    }
}
