package pl.gut.mateusz.exception;

public class NotValidPriceException  extends RuntimeException{
    public NotValidPriceException(String message) {
        super(message);
    }
}
