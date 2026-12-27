package io.github.mavarazo.lookout.season.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;
import java.util.UUID;

public class SeasonNotFoundException extends ErrorResponseException {

    public SeasonNotFoundException(final UUID id) {
        super(HttpStatus.NOT_FOUND, problemDetail(id), null);
    }

    private static ProblemDetail problemDetail(final UUID id) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Season with ID '%s' was not found".formatted(id));

        problem.setTitle("Season not found");
        problem.setType(URI.create("https://lookout.example/problems/season-not-found"));
        problem.setProperty("code", "season.not-found");

        return problem;
    }
}
