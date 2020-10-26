package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.impl.CinemaHallServiceImpl;

@ExtendWith(MockitoExtension.class)
public class CinemaHallServiceTest {

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private CinemaHallServiceImpl cinemaHallService;
}
