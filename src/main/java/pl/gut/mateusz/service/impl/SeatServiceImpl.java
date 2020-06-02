package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.SeatDto;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.service.SeatService;


import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final TicketRepository ticketRepository;

    @Override
    public Set<SeatDto> takenSeats(Long repertoireId) {
        Set<Ticket> seats = ticketRepository
                .findByRepertoire_IdAndDeleted(repertoireId, false);

        return seats
                .stream()
                .map(ticket -> new SeatDto(ticket.getColumnNo(), ticket.getRowNo()))
                .collect(Collectors.toSet());
    }
}
