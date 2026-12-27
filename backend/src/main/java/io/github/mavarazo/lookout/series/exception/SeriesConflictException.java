package io.github.mavarazo.lookout.series.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;

public class SeriesConflictException extends ErrorResponseException {

    public SeriesConflictException(final int extId) {
        super(HttpStatus.CONFLICT, problemDetail(extId), null);
    }

    private static ProblemDetail problemDetail(final int extId) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Series with Ext-ID '%s' already added".formatted(extId));

        problem.setTitle("Series already added");
        problem.setType(URI.create("https://lookout.example/problems/series-conflict-already-added"));
        problem.setProperty("code", "series.conflict-already-added");

        return problem;
    }
}
