package pl.gut.mateusz.mapper.impl;

import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dto.MovieMonthsStatisticsDto;
import pl.gut.mateusz.mapper.MovieMonthsToMovieMonthsDtoMapper;
import pl.gut.mateusz.repository.projection.MovieMonthsStatistics;

import java.time.Month;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MovieMonthsToMovieMonthsDtoMapperImpl implements MovieMonthsToMovieMonthsDtoMapper {

    @Override
    public MovieMonthsStatisticsDto convertStatistics(MovieMonthsStatistics statistics) {
        if (statistics == null) {
            return null;
        } else {
            return MovieMonthsStatisticsDto.builder()
                    .month(Month.of(statistics.getMonthNo()))
                    .amount(statistics.getAmount())
                    .build();
        }
    }

    @Override
    public List<MovieMonthsStatisticsDto> convertStatisticsList(List<MovieMonthsStatistics> list) {
        if (list.isEmpty()) {
            return new LinkedList<>();
        } else {
            return list.stream()
                    .map(this::convertStatistics)
                    .collect(Collectors.toList());
        }
    }
}
