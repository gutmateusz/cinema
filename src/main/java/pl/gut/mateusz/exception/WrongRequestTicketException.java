package pl.gut.mateusz.exception;

public class WrongRequestTicketException extends RuntimeException{
    public WrongRequestTicketException(String message) {
        super(message);
    }
}
