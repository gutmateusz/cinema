package pl.gut.mateusz.exception;

public class NotValidMovieException extends RuntimeException {
    public NotValidMovieException(String message) {
        super(message);
    }
}
