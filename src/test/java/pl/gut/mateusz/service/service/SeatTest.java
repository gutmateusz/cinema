package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.SeatResponseDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.service.impl.SeatServiceImpl;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private RepertoireRepository repertoireRepository;

    @InjectMocks
    private SeatServiceImpl seatService;

    @Test
    @DisplayName("should throw exception if repertoire does not exist")
    void test1A() {
        // GIVEN
        var repertoireId = 1L;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> seatService.takenSeats(repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should return number of taken seats")
    void test1B() {
        // GIVEN
        var repertoireId = 1L;
        var repertoire = getRepertoire();
        Set<Ticket> tickets = getTickets();
        SeatResponseDto responseDto;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        when(ticketRepository.findByRepertoire_IdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(tickets);


        try {
            responseDto = seatService.takenSeats(repertoireId);
        } catch (NotFoundRepertoireException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(3, responseDto.getTakenSeats().size());
    }

    private Repertoire getRepertoire() {
        return Repertoire
                .builder()
                .id(1L)
                .cinemaHall(getCinemaHall())
                .build();
    }

    private Set<Ticket> getTickets() {
        return Set.of(
                Ticket.builder().id(1L).columnNo(1).rowNo(1).build(),
                Ticket.builder().id(2L).columnNo(2).rowNo(2).build(),
                Ticket.builder().id(3L).columnNo(3).rowNo(3).build()
        );
    }

  private CinemaHall getCinemaHall(){
        return CinemaHall.builder().width(10).height(10).build();
  }
}
