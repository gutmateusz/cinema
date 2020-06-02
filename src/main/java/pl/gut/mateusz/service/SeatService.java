package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dto.SeatDto;

import java.util.Set;

public interface SeatService {

    Set<SeatDto> takenSeats(Long repertoireId);
}
