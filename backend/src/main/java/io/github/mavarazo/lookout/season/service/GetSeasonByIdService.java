package io.github.mavarazo.lookout.season.service;

import io.github.mavarazo.lookout.api.model.SeasonDto;
import io.github.mavarazo.lookout.domain.repository.SeasonRepository;
import io.github.mavarazo.lookout.season.exception.SeasonNotFoundException;
import io.github.mavarazo.lookout.season.mapper.SeasonDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GetSeasonByIdService {

    private final SeasonRepository seasonRepository;
    private final SeasonDtoMapper seasonDtoMapper;

    public SeasonDto getSeasonById(final UUID id) {
        return seasonRepository
                .findById(id)
                .map(seasonDtoMapper::mapToSeasonDto)
                .orElseThrow(() -> new SeasonNotFoundException(id));
    }
}
