package pl.gut.mateusz.mapper;

import pl.gut.mateusz.domain.dto.MovieMonthsStatisticsDto;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;

import java.util.List;

public interface MovieMonthsToMovieMonthsDtoMapper {
    MovieMonthsStatisticsDto convertStatistics(MovieMonthsStatistics statistics);

    List<MovieMonthsStatisticsDto> convertStatisticsList(List<MovieMonthsStatistics> list);
}
