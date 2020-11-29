package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.SeatDto;
import pl.gut.mateusz.domain.dto.SeatResponseDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.service.SeatService;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static pl.gut.mateusz.service.impl.RepertoireServiceImpl.REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final TicketRepository ticketRepository;
    private final RepertoireRepository repertoireRepository;

    @Override
    public SeatResponseDto takenSeats(Long repertoireId) throws NotFoundRepertoireException {
        SeatResponseDto seatResponseDto = new SeatResponseDto();
        Set<SeatDto> takenSeats;

        Repertoire repertoire = getRepertoire(repertoireId);
        takenSeats = getTakenSeats(repertoireId);

        createDtoResponse(seatResponseDto, takenSeats, repertoire);
        return seatResponseDto;
    }

    private Repertoire getRepertoire(Long repertoireId) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException(REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Set<SeatDto> getTakenSeats(Long repertoireId) {
        Set<Ticket> seats = ticketRepository
                .findByRepertoire_IdAndDeleted(repertoireId, false);
        return seats
                .stream()
                .map(ticket -> new SeatDto(ticket.getColumnNo(), ticket.getRowNo()))
                .collect(Collectors.toSet());
    }

    private void createDtoResponse(SeatResponseDto seatResponseDto, Set<SeatDto> takenSeats, Repertoire repertoire) {
        seatResponseDto.setRowCounts(repertoire.getCinemaHall().getWidth());
        seatResponseDto.setSeatsPerRow(repertoire.getCinemaHall().getHeight());
        seatResponseDto.setTakenSeats(takenSeats);
    }
}
