package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.RepertoireService;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RepertoireServiceImpl implements RepertoireService {

    private final RepertoireRepository repertoireRepository;

    @Override
    public Repertoire save(Repertoire repertoire) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository
                .findByStartAndMovie_IdAndCinemaHall_Id(
                        repertoire.getStart(), repertoire.getMovie().getId(), repertoire.getCinemaHall().getId());

        if (optionalRepertoire.isPresent()) {
            throw new EntityExistsException("Given repertoire already exist in database");
        }

        return repertoireRepository.save(repertoire);
    }

    @Override
    public Repertoire update(Repertoire repertoire) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoire.getId(), false);

        return optionalRepertoire
                .map(repertoireDb -> {
                    repertoire.setCreatedBy(repertoireDb.getCreatedBy());
                    repertoire.setCreatedDate(repertoireDb.getCreatedDate());
                    return repertoireRepository.save(repertoire);
                })
                .orElseThrow(() -> new EntityNotFoundException("Repertoire does not exist in database"));
    }

    @Override
    public Repertoire getById(Long id) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        return optionalRepertoire
                .orElseThrow(() -> new EntityNotFoundException("Can not find repertoire with id " + id));
    }

    @Override
    public void deleteById(Long id) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        optionalRepertoire.ifPresent(repertoire -> {
            repertoire.setDeleted(true);
            repertoireRepository.save(repertoire);
        });
    }

    @Override
    public Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable) {
        return repertoireRepository.findByMovie_IdAndDeleted(movieId, false, pageable);
    }

    @Override
    public Set<Repertoire> getAll() {
        return repertoireRepository.getByAndDeleted(false);
    }
}
