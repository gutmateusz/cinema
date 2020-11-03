package pl.gut.mateusz.service.service;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

import static org.assertj.core.api.Assertions.fail;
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


    @Test
    @DisplayName("should return not null set")
    public void test1A() {
        var dateFrom = LocalDate.now().minusYears(1);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");
        Pageable pageable = PageRequest.of(0, 10);
        List<Customer> customers = getCustomers();

        when(customerRepository.getProfitableCustomers(
                eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(minPrice)
        )).thenReturn(customers);

        Page<Customer> customerPage;
        try {
            customerPage = statisticsService.getOftenCustomers(dateFrom, dateTo, minPrice, pageable);
        } catch (NotFoundStatisticsException e) {
            fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(customerPage);
    }

    @Test
    @DisplayName("should return correct amount of elements ")
    public void test1B() {
        var dateFrom = LocalDate.now().minusYears(1);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");
        Pageable pageable = PageRequest.of(0, 10);
        List<Customer> customers = List.of();

        when(customerRepository.getProfitableCustomers(
                eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(minPrice)
        )).thenReturn(customers);

        Page<Customer> customerPage;
        try {
            customerPage = statisticsService.getOftenCustomers(dateFrom, dateTo, minPrice, pageable);
        } catch (NotFoundStatisticsException e) {
            fail("Unexpected exception", e);
            return;
        }

        // THEN
        Assertions.assertEquals(0, customerPage.getContent().size());
    }

    @Test
    @DisplayName("should return correct amount of elements")
    public void test2A() {


    }


    @Test
    @DisplayName("should return incorrect amount of elements")
    public void test2B() {


    }

    @Test
    @DisplayName("should return correct amount of elements")
    public void test3A() {


    }


    @Test
    @DisplayName("should return incorrect amount of elements")
    public void test3B() {


    }


    @Test
    @DisplayName("should return correct amount of elements")
    public void test4A() {
        // GIVEN
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);
        //  when()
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
    @DisplayName("should check if returning type is null and if is equal to the expected value")
    public void test4B() {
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
    @DisplayName("should check if earlier realised Movie is before later released Movie")
    public void test5A() {
        var dateFrom = LocalDate.now().minusYears(10);
        var dateTo = LocalDate.now();
        var movies = getMovieList();


        when(movieRepository.getSortedAccordingPremierDate(
                eq(dateFrom), eq(dateTo), eq(false)
        )).thenReturn(movies);


        List<Movie> resultedList = statisticsService.getSortedPremiersDate(dateFrom, dateTo);

        Assertions.assertTrue(resultedList.get(0).getReleaseDate().isBefore(resultedList.get(1).getReleaseDate()));
    }

    @Test
    @DisplayName("should check if later realised Movie is after earlier released Movie")
    public void test5B() {
        var dateFrom = LocalDate.now().minusYears(10);
        var dateTo = LocalDate.now();
        var movies = getMovieList();


        when(movieRepository.getSortedAccordingPremierDate(
                eq(dateFrom), eq(dateTo), eq(false)
        )).thenReturn(movies);


        List<Movie> resultedList = statisticsService.getSortedPremiersDate(dateFrom, dateTo);

        Assertions.assertTrue(resultedList.get(3).getReleaseDate().isAfter(resultedList.get(2).getReleaseDate()));
    }


    private List<Customer> getCustomers() {
        return List.of(
                Customer.builder().id(1L).build(),
                Customer.builder().id(2L).build(),
                Customer.builder().id(3L).build(),
                Customer.builder().id(4L).build()
        );
    }

    private List<Movie> getMovieList() {
        return List.of(
                Movie.builder().id(1L).releaseDate(LocalDate.now().minusMonths(12)).build(),
                Movie.builder().id(2L).releaseDate(LocalDate.now().minusMonths(11)).build(),
                Movie.builder().id(3L).releaseDate(LocalDate.now().minusMonths(10)).build(),
                Movie.builder().id(4L).releaseDate(LocalDate.now().minusMonths(9)).build()
        );
    }
}
