package io.github.mavarazo.lookout.tmdb;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@ConfigurationProperties(prefix = "lookout.tmdb")
@Validated
public record TmdbProperties(
        @NotNull URI baseUrl,
        @NotBlank String accessToken,
        @Valid Image image) {
    public record Image(@NotBlank String w500BaseUrl) {}
}
