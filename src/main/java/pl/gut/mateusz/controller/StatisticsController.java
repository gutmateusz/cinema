package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.dto.MovieMonthsStatisticsDto;
import pl.gut.mateusz.domain.dto.UserDto;
import pl.gut.mateusz.exception.NotFoundStatisticsException;
import pl.gut.mateusz.mapper.CustomerMapper;
import pl.gut.mateusz.mapper.MovieMapper;
import pl.gut.mateusz.mapper.MovieMonthsToMovieMonthsDtoMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.repository.projection.MovieGenreStatistics;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;
import pl.gut.mateusz.service.StatisticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profitable")
public class StatisticsController {

    private final CustomerMapper customerMapper;
    private final StatisticsService statisticsService;
    private final MovieMapper movieMapper;
    private final MovieMonthsToMovieMonthsDtoMapper movieMonthsToMovieMonthsDtoMapper;


    @PreAuthorize("@securityServiceImpl.hasOwnAccessOrContains('ROLE_ADMIN','ROLE_MANAGER')")
    @GetMapping("/customers")
    public ResponseEntity<ApiResponseDto<Page<UserDto>>> getProfitableCustomers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam BigDecimal minPrice, @RequestParam Integer page, @RequestParam Integer size
    ) {
        Page<Customer> customers;

        try {
            customers = statisticsService.getOftenCustomers(dateFrom, dateTo, minPrice, PageRequest.of(page, size));
        } catch (NotFoundStatisticsException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);

        }

        Page<UserDto> dto = customerMapper.pageCustomerToPageUserDto(customers);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessOrContains('ROLE_ADMIN','ROLE_MANAGER')")
    @GetMapping("/genres")
    public ResponseEntity<ApiResponseDto<List<MovieGenreStatistics>>> getProfitableGenres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        List<MovieGenreStatistics> genres;
        try {
            genres = statisticsService.getProfitableGenres(dateFrom, dateTo);
        } catch (NotFoundStatisticsException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }


        return ApiResponseMapperNotificator.responseEntity(genres);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessOrContains('ROLE_ADMIN','ROLE_MANAGER')")
    @GetMapping("/movies")
    public ResponseEntity<ApiResponseDto<Page<MovieDto>>> getMostProfitableMovies(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam Integer page, @RequestParam Integer size) {
        Page<Movie> movies;

        try {
            movies = statisticsService.getProfitableMovies(dateFrom, dateTo, PageRequest.of(page, size));
        } catch (NotFoundStatisticsException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        Page<MovieDto> dto = movieMapper.pageMovieToPageMovieDto(movies);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessOrContains('ROLE_ADMIN','ROLE_MANAGER')")
    @GetMapping("/months")
    public ResponseEntity<ApiResponseDto<List<MovieMonthsStatisticsDto>>> getTicketAccordingMonthsDesc(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        List<MovieMonthsStatistics> movieMonthsStatistics;
        try {
            movieMonthsStatistics = statisticsService.getTicketAccordingMonthsDesc(dateFrom, dateTo);
        } catch (NotFoundStatisticsException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        List<MovieMonthsStatisticsDto> dto = movieMonthsToMovieMonthsDtoMapper.convertStatisticsList(movieMonthsStatistics);

        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessOrContains('ROLE_ADMIN','ROLE_MANAGER')")
    @GetMapping("/premiers")
    public ResponseEntity<ApiResponseDto<List<Movie>>> getSortedPremiersDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        List<Movie> dto;
        try {
            dto = statisticsService.getSortedPremiersDate(dateFrom, dateTo);
        } catch (NotFoundStatisticsException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
