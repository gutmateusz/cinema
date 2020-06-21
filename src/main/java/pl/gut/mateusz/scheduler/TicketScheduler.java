package pl.gut.mateusz.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.enums.TicketStatus;
import pl.gut.mateusz.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TicketScheduler {

    private final TicketRepository ticketRepository;

    @Scheduled(fixedRate = 1000 * 60)
    public void setUsedTickets() {
        Set<Ticket> tickets = ticketRepository
                .findByRepertoireDataTimeStartAndTicketStatus(LocalDateTime.now(), TicketStatus.ORDERED);

        tickets
                .forEach(ticket -> {
                    ticket.setTicketStatus(TicketStatus.USED);
                    ticketRepository.save(ticket);
                });
    }
}
