package pl.gut.mateusz.exception;

public class NotValidUserException extends RuntimeException{
    public NotValidUserException(String message) {
        super(message);
    }
}
