package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.mapper.AddressMapper;
import pl.gut.mateusz.mapper.CinemaMapper;

@Component
@RequiredArgsConstructor
public class CinemaMapperImpl implements CinemaMapper {


    private final AddressMapper addressMapper;

    @Override
    public CinemaDto cinemaToCinemaDto(Cinema cinema) {
        return cinema == null ? null : CinemaDto.builder()
                .id(cinema.getId())
                .name(cinema.getName())
                .address(addressMapper.addressToAddressDto(cinema.getAddress()))
                .build();
    }

    @Override
    public Cinema cinemaDtoToCinema(CinemaDto cinemaDto) {
        return cinemaDto == null ? null : Cinema.builder()
                .id(cinemaDto.getId())
                .name(cinemaDto.getName())
                .address(addressMapper.addressDtoToAddress(cinemaDto.getAddress()))
                .build();
    }

    @Override
    public Page<CinemaDto> pageCinemaToPageCinemaDto(Page<Cinema> page) {
        return page == null ? null : page.map(this::cinemaToCinemaDto);
    }
}
