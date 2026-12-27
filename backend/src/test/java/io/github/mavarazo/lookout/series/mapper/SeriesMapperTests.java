package io.github.mavarazo.lookout.series.mapper;

import io.github.mavarazo.lookout.domain.entity.Series;
import io.github.mavarazo.lookout.tmdb.model.TmdbSeriesDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SeriesMapperTests {

    private final SeriesMapper sut = Mappers.getMapper(SeriesMapper.class);

    @Test
    void should_default_null_in_production_to_false_when_creating() {
        // arrange
        final TmdbSeriesDto tmdbSeriesDto =
                TmdbSeriesDto.builder().id(42).inProduction(null).build();

        // act
        final Series result = sut.mapToSeries(tmdbSeriesDto);

        // assert
        assertThat(result.isInProduction()).isFalse();
    }

    @Test
    void should_default_null_in_production_to_false_when_updating() {
        // arrange
        final Series series = Series.builder()
                .inProduction(true)
                .name("Old name")
                .numberOfSeasons(3)
                .popularity(12.5)
                .voteAverage(8.0)
                .voteCount(100L)
                .build();
        final TmdbSeriesDto tmdbSeriesDto =
                TmdbSeriesDto.builder().id(42).inProduction(null).build();

        // act
        sut.updateSeries(series, tmdbSeriesDto);

        // assert
        assertThat(series.isInProduction()).isFalse();
        assertThat(series.getName()).isNull();
        assertThat(series.getNumberOfSeasons()).isNull();
        assertThat(series.getPopularity()).isNull();
        assertThat(series.getVoteAverage()).isNull();
        assertThat(series.getVoteCount()).isNull();
    }

    @Test
    void should_map_nullable_fields() {
        // arrange
        final TmdbSeriesDto tmdbSeriesDto = TmdbSeriesDto.builder()
                .id(42)
                .name("Named")
                .firstAirDate(LocalDate.of(2024, 1, 2))
                .inProduction(true)
                .numberOfSeasons(2)
                .numberOfEpisodes(20)
                .popularity(123.456)
                .voteAverage(7.5)
                .voteCount(1000L)
                .build();

        // act
        final Series result = sut.mapToSeries(tmdbSeriesDto);

        // assert
        assertThat(result)
                .returns(42, Series::getExtId)
                .returns("Named", Series::getName)
                .returns(LocalDate.of(2024, 1, 2), Series::getFirstAirDate)
                .returns(true, Series::isInProduction)
                .returns(2, Series::getNumberOfSeasons)
                .returns(20, Series::getNumberOfEpisodes)
                .returns(123.456, Series::getPopularity)
                .returns(7.5, Series::getVoteAverage)
                .returns(1000L, Series::getVoteCount);
    }
}
