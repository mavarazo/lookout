package io.github.mavarazo.lookout.episode.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;
import java.util.UUID;

public class EpisodeNotFoundException extends ErrorResponseException {

    public EpisodeNotFoundException(final UUID id) {
        super(HttpStatus.NOT_FOUND, problemDetail(id), null);
    }

    private static ProblemDetail problemDetail(final UUID id) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Episode with ID '%s' was not found".formatted(id));

        problem.setTitle("Episode not found");
        problem.setType(URI.create("https://lookout.example/problems/episode-not-found"));
        problem.setProperty("code", "episode.not-found");

        return problem;
    }
}
