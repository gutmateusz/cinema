package pl.gut.mateusz.exception;

public class NotValidLoyaltyCardException extends RuntimeException{
    public NotValidLoyaltyCardException(String message) {
        super(message);
    }
}
