package pl.gut.mateusz.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum Errors {
    ADDRESS("Address does not exist", "Address is not not correct"),
    USER("User does not exists", "User is not valid"),
    CINEMA("Cinema does not exists", "Cinema is not correct"),
    CINEMA_HALL("Cinema hall does not exists", "Cinema hall is not valid"),
    LOYALTY_CARD("Loyalty card does not exists", "Loyalty card is not valid"),
    MOVIE("Movie does not exists", "Movie is not valid"),
    PRICE("Price does not exist", "Price is not valid"),
    REPERTOIRE("Repertoire does not exist", "Repertoire is not valid"),
    TICKET("Ticket does not exist", "Ticket is not valid");

    private final String dscExists;
    private final String dscValid;
}
