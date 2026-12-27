package io.github.mavarazo.lookout.episode.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;
import java.util.UUID;

public class EpisodeNotAiredException extends ErrorResponseException {

    public EpisodeNotAiredException(final UUID id) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, problemDetail(id), null);
    }

    private static ProblemDetail problemDetail(final UUID id) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Episode with ID '%s' is not aired yet, mutation is not possible".formatted(id));

        problem.setTitle("Episode not aired");
        problem.setType(URI.create("https://lookout.example/problems/episode-not-aired"));
        problem.setProperty("code", "episode.not-aired");

        return problem;
    }
}
