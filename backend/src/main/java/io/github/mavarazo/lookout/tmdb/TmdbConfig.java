package io.github.mavarazo.lookout.tmdb;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.event.Level;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

@Configuration
@EnableConfigurationProperties(TmdbProperties.class)
@RequiredArgsConstructor
@Slf4j
public class TmdbConfig {

    private final TmdbProperties tmdbProperties;

    @Bean
    public RestClient tmdbClient() {
        final TmdbProperties tmdbProperties = this.tmdbProperties;

        return RestClient.builder()
                .baseUrl(tmdbProperties.baseUrl())
                .defaultHeaders(httpHeaders -> httpHeaders.setBearerAuth(tmdbProperties.accessToken()))
                .defaultStatusHandler(HttpStatusCode::is4xxClientError, (req, res) -> {
                    log.atLevel(Level.DEBUG)
                            .addKeyValue("method", req.getMethod())
                            .addKeyValue("uri", req.getURI().toString())
                            .addKeyValue("statusCode", res.getStatusCode())
                            .log("Received client error response: '{}'", res.getStatusText());

                    throw HttpClientErrorException.create(
                            res.getStatusCode(),
                            res.getStatusText(),
                            res.getHeaders(),
                            res.getBody().readAllBytes(),
                            StandardCharsets.UTF_8);
                })
                .defaultStatusHandler(HttpStatusCode::is5xxServerError, (req, res) -> {
                    log.atLevel(Level.DEBUG)
                            .addKeyValue("method", req.getMethod())
                            .addKeyValue("uri", req.getURI().toString())
                            .addKeyValue("statusCode", res.getStatusCode())
                            .log("Received server error response: '{}'", res.getStatusText());

                    throw HttpServerErrorException.create(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            res.getStatusText(),
                            res.getHeaders(),
                            res.getBody().readAllBytes(),
                            StandardCharsets.UTF_8);
                })
                .build();
    }
}
