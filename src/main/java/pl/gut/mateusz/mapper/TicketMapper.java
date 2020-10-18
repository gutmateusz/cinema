package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.TicketDto;

import java.util.Set;

public interface TicketMapper {

    TicketDto ticketToTicketDto(Ticket ticket);

    Ticket ticketDtoToTicket(TicketDto ticketDto);

    Set<TicketDto> listTicketToListTicketDto(Set<Ticket> tickets);

    Page<TicketDto> pageTicketToPageTicketDto(Page<Ticket> tickets);

    void ticketDtoToTicket(Ticket dbTicket, TicketDto ticketDto);
}
