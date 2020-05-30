package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
