package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByRepertoire_IdAndRowNoAndColumnNo(Long repertoireId, Integer rowNo, Integer colNo);

    Optional<Ticket> findByIdAndDeleted(Long id, boolean deleted);

    Page<Ticket> findByCustomer_Id(Long customerId, Pageable pageable);

    Set<Ticket> findByCustomer_Id(Long customerId);

    Set<Ticket> findByRepertoireDataTimeStartAndTicketStatus(LocalDateTime date, TicketStatus ticketStatus);

    Set<Ticket> findByRepertoire_IdAndDeleted(Long repertoireId, boolean deleted);


}
