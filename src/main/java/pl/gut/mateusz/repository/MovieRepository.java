package pl.gut.mateusz.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.repository.projection.MovieGenreStatistics;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    Optional<Movie> findByTitleAndDurationAndReleaseDateAndGenre(String title, Integer duration,
                                                                 LocalDate releaseDate, Genre genre);

    Optional<Movie> findByIdAndDeleted(Long id, boolean deleted);

    Page<Movie> findByAndDeleted(boolean deleted, Pageable pageable);

    Set<Movie> findByAndDeleted(boolean deleted);

    @Query("FROM Movie WHERE id = ?1 AND deleted = 0")
    Movie findByIdNotDeleted(Long id);

    @Query("SELECT m FROM Movie m WHERE m.title LIKE ?1% AND m.deleted = ?2")
    Set<Movie> getByTitleForAutoComplete(String title, boolean deleted);

    @Query("select m.genre as genre, sum(p.pricePln) as price " +
            "FROM Movie m " +
            "JOIN m.repertoires r " +
            "JOIN r.tickets t " +
            "JOIN t.price p " +
            "WHERE t.createdDate >= ?1 " +
            "AND t.createdDate <= ?2 " +
            "AND m.deleted = ?3 " +
            "ORDER BY price DESC ")
    List<MovieGenreStatistics> getMostProfitableGenre(LocalDateTime dateFrom, LocalDateTime dateTo, boolean deletedMovie);

    @Query(value = "SELECT m, sum(p.pricePln) as prices " +
            "FROM Movie m " +
            "JOIN m.repertoires r " +
            "JOIN r.tickets t " +
            "JOIN t.price p " +
            "WHERE t.createdDate >= ?1 " +
            "AND t.createdDate <= ?2 " +
            "ORDER BY prices DESC ")
    List<Movie> getProfitableMovies(LocalDateTime dateFrom, LocalDateTime dateTo);

    @Query(value = "SELECT m " +
            "FROM Movie m " +
            "WHERE m.releaseDate >= ?1 " +
            "AND m.releaseDate <= ?2 " +
            "AND m.deleted = ?3 " +
            "ORDER BY m.releaseDate DESC ")
    List<Movie> getSortedAccordingPremierDate(LocalDate dateFrom, LocalDate dateTo, boolean deleted);

}
