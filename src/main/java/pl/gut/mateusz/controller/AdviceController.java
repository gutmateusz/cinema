package pl.gut.mateusz.controller;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.gut.mateusz.exception.*;

@RestControllerAdvice
public class AdviceController {

    @ExceptionHandler(NotFoundRepertoireException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFoundRepertoireHandler(NotFoundRepertoireException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidAddressException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFoundAddressHandler(NotValidAddressException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidCinemaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFoundCinemaHandler(NotValidCinemaException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidCustomerException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notValidCustomerHandler(NotValidCustomerException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidEmployeeException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notValidEmployeeHandler(NotValidEmployeeException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidLoyaltyCardException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notValidLoyaltyCardHandler(NotValidLoyaltyCardException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidPriceException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notValidPriceHandler(NotValidPriceException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(NotValidUserException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notValidUserHandler(NotValidUserException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(WrongRequestTicketException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String wrongRequestTicketHandler(WrongRequestTicketException ex) {
        return ex.getMessage();
    }
}
