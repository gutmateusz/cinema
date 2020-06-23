package pl.gut.mateusz.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum Errors {
    ADDRESS("Address does not exist", "Address already exists", "Address is not not correct"),
    CUSTOMER("Customer does not exists", "Customer already exists", "Customer is not valid"),
    EMPLOYEE("Employee does not exists", "Employee already exists", "Employee is not valid"),
    CINEMA("Cinema does not exists", "Cinema already exists", "Cinema is not correct"),
    CINEMA_HALL("Cinema hall does not exists", "Cinema hall already exists", "Cinema hall is not valid"),
    LOYALTY_CARD("Loyalty card does not exists", "Loyalty card already exists", "Loyalty card is not valid"),
    MOVIE("Movie does not exists", "Movie already exists", "Movie is not valid"),
    PRICE("Price does not exist", "Price already exists", "Price is not valid"),
    REPERTOIRE("Repertoire does not exist", "Repertoire already exists", "Repertoire is not valid"),
    TICKET("Ticket does not exist", "Ticket already exists", "Ticket is not valid");

    private final String dscNotExists;
    private final String dscExists;
    private final String dscNotValid;
}
