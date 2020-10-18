package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.exception.*;


public interface TicketService {
    Ticket buyByInternet(Ticket ticket) throws NotValidTicketException, NotFoundCustomerException,
            NotValidCinemaHallException, NotFoundRepertoireException, NotFoundPriceException;

    Ticket buyOnSite(Long customerId, Ticket ticket) throws NotValidCinemaHallException, NotFoundRepertoireException,
            NotFoundEmployeeException, NotFoundCustomerException, NotValidTicketException, NotFoundPriceException;

    Ticket update(Long ticketId, Ticket destTicket) throws NotValidTicketException, NotValidCinemaHallException, NotFountTicketException;

    Ticket getById(Long id) throws NotFountTicketException;

    Page<Ticket> getPageByCustomerId(Long customerId, Pageable pageable);

    void deleteById(Long id) throws NotFountTicketException;

    void cancelTicket(Long id) throws NotValidTicketException, NotFountTicketException;

    void suspendTicket(Long id) throws NotValidTicketException, NotFountTicketException;

}
