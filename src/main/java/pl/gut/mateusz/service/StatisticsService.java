package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundStatisticsException;
import pl.gut.mateusz.repository.projection.MovieGenreStatistics;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {
    Page<Customer> getOftenCustomers(LocalDate dateFrom, LocalDate dateTo, BigDecimal minPrice, Pageable pageable) throws NotFoundStatisticsException;

    List<MovieGenreStatistics> getProfitableGenres(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException;

    List<MovieMonthsStatistics> getTicketAccordingMonthsDesc(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException;

    Page<Movie> getProfitableMovies(LocalDate dateFrom, LocalDate dateTo, Pageable pageable) throws NotFoundStatisticsException;

    List<Movie> getSortedPremiersDate(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException;
}
