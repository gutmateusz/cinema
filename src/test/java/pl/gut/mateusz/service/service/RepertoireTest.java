package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.impl.RepertoireServiceImpl;

@ExtendWith(MockitoExtension.class)
public class RepertoireTest {

    @Mock
    private RepertoireRepository repertoireRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CinemaHallRepository cinemaHallRepository;

    @InjectMocks
    private RepertoireServiceImpl repertoireService;
}
