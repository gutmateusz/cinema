package pl.gut.mateusz.service.service;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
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
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.exception.NotFoundStatisticsException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.repository.projection.MovieGenreStatistics;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;
import pl.gut.mateusz.service.impl.StatisticsServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsTest {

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
    void test1A() {
        // GIVEN
        var dateFrom = LocalDate.now().minusYears(1);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");
        Pageable pageable = PageRequest.of(0, 10);
        List<Customer> customers = getCustomers();

        when(customerRepository.getProfitableCustomers(
                eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(minPrice)
        )).thenReturn(customers);

        // WHEN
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
    void test1B() {
        // GIVEN
        var dateFrom = LocalDate.now().minusYears(1);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");
        Pageable pageable = PageRequest.of(0, 10);
        List<Customer> customers = List.of();

        when(customerRepository.getProfitableCustomers(
                eq(dateFrom.atStartOfDay()), eq(dateTo.atTime(LocalTime.MAX)), eq(false), eq(minPrice)
        )).thenReturn(customers);
        // WHEN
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
    void test2A() {
        // GIVEN
        LocalDate daysBefore20 = LocalDate.now().minusDays(20);
        LocalDate now = LocalDate.now();
        List<MovieGenreStatistics> mockedStatistics = new ArrayList<>();
        @Data
        @AllArgsConstructor
        class MovieGenreStatisticsMocked implements MovieGenreStatistics {
            Genre genre;
            BigDecimal price;
        }
        mockedStatistics.add(new MovieGenreStatisticsMocked(Genre.ACTION, new BigDecimal(10)));
        mockedStatistics.add(new MovieGenreStatisticsMocked(Genre.THRILLER, new BigDecimal(20)));
        mockedStatistics.add(new MovieGenreStatisticsMocked(Genre.COMEDY, new BigDecimal(30)));
        mockedStatistics.add(new MovieGenreStatisticsMocked(Genre.DRAMA, new BigDecimal(15)));
        mockedStatistics.add(new MovieGenreStatisticsMocked(Genre.SCIENCE_FICTION, new BigDecimal(25)));

        when(movieRepository.getMostProfitableGenre(eq(daysBefore20.atStartOfDay()), eq(now.atTime(LocalTime.MAX)), eq(false)))
                .thenReturn(mockedStatistics);

        // WHEN
        List<MovieGenreStatistics> movieGenreStatistics = null;
        try {
            movieGenreStatistics = statisticsService.getProfitableGenres(LocalDate.now().minusDays(20), LocalDate.now());
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(movieGenreStatistics, "MovieGenreStatistics is null");
        Assertions.assertEquals(mockedStatistics.size(), movieGenreStatistics.size()
                , "It should be MovieGenreStatistics: " + mockedStatistics.size());
    }


    @Test
    @DisplayName("should return incorrect amount of elements")
    void test2B() {
        // GIVEN

        // WHEN

        // THEN

    }

    @Test
    @DisplayName("should return correct amount of elements")
    void test3A() {
        // GIVEN
        LocalDate daysBefore20 = LocalDate.now().minusDays(20);
        LocalDate now = LocalDate.now();
        List<MovieMonthsStatistics> mockedTicketAccordingMonths = new ArrayList<>();
        @Data
        @AllArgsConstructor
        class MovieMonthsStatisticsMocked implements MovieMonthsStatistics {
            private Month month;
            private Long amount;
        }
        mockedTicketAccordingMonths.add(new MovieMonthsStatisticsMocked(Month.APRIL, 1L));
        mockedTicketAccordingMonths.add(new MovieMonthsStatisticsMocked(Month.AUGUST, 2L));
        mockedTicketAccordingMonths.add(new MovieMonthsStatisticsMocked(Month.DECEMBER, 3L));
        mockedTicketAccordingMonths.add(new MovieMonthsStatisticsMocked(Month.JANUARY, 4L));
        mockedTicketAccordingMonths.add(new MovieMonthsStatisticsMocked(Month.JULY, 5L));

        when(ticketRepository.getSortedTickets(eq(daysBefore20.atStartOfDay()), eq(now.atTime(LocalTime.MAX))))
                .thenReturn(mockedTicketAccordingMonths);

        // WHEN
        List<MovieMonthsStatistics> ticketAccordingMonths;

        try {
            ticketAccordingMonths = statisticsService.getTicketAccordingMonthsDesc(LocalDate.now().minusDays(20), LocalDate.now());
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(ticketAccordingMonths, "MovieGenreStatistics is null");
        Assertions.assertEquals(mockedTicketAccordingMonths.size(), ticketAccordingMonths.size()
                , "It should be MovieGenreStatistics: " + mockedTicketAccordingMonths.size());
    }


    @Test
    @DisplayName("should return incorrect amount of elements")
    void test3B() {
        // GIVEN

        // WHEN

        // THEN

    }


    @Test
    @DisplayName("should return correct amount of elements")
    void test4A() {
        // GIVEN
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);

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
    void test4B() {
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
    void test5A() {
        // GIVEN
        var dateFrom = LocalDate.now().minusYears(10);
        var dateTo = LocalDate.now();
        var movies = getMovieList();


        when(movieRepository.getSortedAccordingPremierDate(
                eq(dateFrom), eq(dateTo), eq(false)
        )).thenReturn(movies);

        // WHEN
        List<Movie> resultedList;
        try {
            resultedList = statisticsService.getSortedPremiersDate(dateFrom, dateTo);
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertTrue(resultedList.get(0).getReleaseDate().isBefore(resultedList.get(1).getReleaseDate()));
    }

    @Test
    @DisplayName("should check if later realised Movie is after earlier released Movie")
    void test5B() {
        // GIVEN
        var dateFrom = LocalDate.now().minusYears(10);
        var dateTo = LocalDate.now();
        var movies = getMovieList();


        when(movieRepository.getSortedAccordingPremierDate(
                eq(dateFrom), eq(dateTo), eq(false)
        )).thenReturn(movies);

        // WHEN
        List<Movie> resultedList;
        try {
            resultedList = statisticsService.getSortedPremiersDate(dateFrom, dateTo);
        } catch (NotFoundStatisticsException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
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
