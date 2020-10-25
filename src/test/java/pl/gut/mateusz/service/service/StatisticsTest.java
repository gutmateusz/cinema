package pl.gut.mateusz.service.service;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundStatisticsException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.service.impl.StatisticsServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StatisticsTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private StatisticsServiceImpl statisticsService;

    @Spy
    Page<Customer> customerPage;


    @Test
    @DisplayName("get the most profitable movies returns empty movie")/* ok*/
    public void testZy() {
        // GIVEN
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);
        //  when() // jak obsluzyc wyjatek
        List<Movie> movies = Lists.newArrayList();
        when(movieRepository.getProfitableMovies(eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX))))
            .thenReturn(movies);

        // WHEN
        Page<Movie> returnedMovies;
        try {
            returnedMovies = statisticsService.getProfitableMovies(dateFrom, dateTo, pageable);
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(returnedMovies);
    }

    @Test
    @DisplayName("get the most profitable movies returns one movie")/* ok!!*/
    public void testZz() {
        // GIVEN
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);
        Movie movie = Movie.builder().id(1L).title("movieMockedTitle").build();
        List<Movie> movies = Lists.newArrayList(movie);
        when(movieRepository.getProfitableMovies(eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX))))
            .thenReturn(movies);

        // WHEN
        Page<Movie> returnedMovies;
        try {
            returnedMovies = statisticsService.getProfitableMovies(dateFrom, dateTo, pageable);
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(returnedMovies);
        Assertions.assertNotNull(returnedMovies.getContent());
        Assertions.assertEquals(1, returnedMovies.getContent().size());
    }


    @Test
    @DisplayName("should throw exception if dateTo is before dateFrom")
    public void test1A() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();

        //  when() // jak obsluzyc wyjatek

    }

    @Test
    @DisplayName("when method returns the most often Customers")
    public void test1B() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");

    }

    @Test
    @DisplayName("should throw exception if dateTo is before dateFrom")
    public void test2A() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");


    }
    @Test
    @DisplayName("when method returns sorted Premier date")
    public void test2B() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");


    }
}
