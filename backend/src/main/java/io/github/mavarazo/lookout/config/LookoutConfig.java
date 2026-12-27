package io.github.mavarazo.lookout.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties(LookoutProperties.class)
public class LookoutConfig {

    @Bean
    public Clock clock(final LookoutProperties lookoutProperties) {
        return Clock.system(ZoneId.of(lookoutProperties.timeZone()));
    }
}
