package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dto.SeatResponseDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;

public interface SeatService {
    SeatResponseDto takenSeats(Long repertoireId) throws NotFoundRepertoireException;
}
