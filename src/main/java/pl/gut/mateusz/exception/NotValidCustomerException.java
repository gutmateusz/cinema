package pl.gut.mateusz.exception;

public class NotValidCustomerException extends RuntimeException{
    public NotValidCustomerException(String message) {
        super(message);
    }
}
