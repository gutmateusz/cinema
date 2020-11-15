package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundStatisticsException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.repository.projection.MovieGenreStatistics;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;
import pl.gut.mateusz.service.StatisticsService;
import pl.gut.mateusz.utils.date.DateFromAndToValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final CustomerRepository customerRepository;
    private final MovieRepository movieRepository;
    private final TicketRepository ticketRepository;

    @Override
    public Page<Customer> getOftenCustomers(LocalDate dateFrom, LocalDate dateTo,
                                            BigDecimal minPrice, Pageable pageable) throws NotFoundStatisticsException {
        DateFromAndToValidator.validDate(dateFrom, dateTo);

        List<Customer> customers = customerRepository.getProfitableCustomers(dateFrom.atStartOfDay(),
                dateTo.atTime(LocalTime.MAX), false, minPrice);

        return new PageImpl<>(customers, pageable, customers.size());
    }

    @Override
    public List<MovieGenreStatistics> getProfitableGenres(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException {
        DateFromAndToValidator.validDate(dateFrom, dateTo);

        return movieRepository.getMostProfitableGenre(dateFrom.atStartOfDay(), dateTo.atTime(LocalTime.MAX), false);
    }

    @Override
    public List<MovieMonthsStatistics> getTicketAccordingMonthsDesc(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException {
        DateFromAndToValidator.validDate(dateFrom, dateTo);
        return ticketRepository.getSortedTickets(dateFrom.atStartOfDay(), dateTo.atTime(LocalTime.MAX));
    }


    @Override
    public Page<Movie> getProfitableMovies(LocalDate dateFrom, LocalDate dateTo, Pageable pageable) throws NotFoundStatisticsException {
        DateFromAndToValidator.validDate(dateFrom, dateTo);

        List<Movie> movies = movieRepository.getProfitableMovies(dateFrom.atStartOfDay(), dateTo.atTime(LocalTime.MAX));

        return new PageImpl<>(movies, pageable, movies.size());
    }

    @Override
    public List<Movie> getSortedPremiersDate(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException {
        DateFromAndToValidator.validDate(dateFrom, dateTo);
        return movieRepository.getSortedAccordingPremierDate(dateFrom, dateTo, false);
    }
}
