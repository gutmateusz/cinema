package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.RepertoireDto;

import java.util.Set;

public interface RepertoireMapper {

    RepertoireDto repertoireToRepertoireDto(Repertoire repertoire);

    Repertoire repertoireDtoToRepertoire(RepertoireDto repertoireDto);

    Page<RepertoireDto> pageRepertoireToPageRepertoireDto(Page<Repertoire> page);

    Set<RepertoireDto> setRepertoireToSetRepertoireDto(Set<Repertoire> repertoires);
}
