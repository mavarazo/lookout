package io.github.mavarazo.lookout.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "lookout")
@Validated
public record LookoutProperties(
        @NotBlank String timeZone, @Valid Series series) {

    public record Series(@Valid Refresh refresh) {
        public record Refresh(@NotBlank String cron) {}
    }
}
