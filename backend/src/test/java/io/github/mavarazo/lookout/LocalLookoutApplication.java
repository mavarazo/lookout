package io.github.mavarazo.lookout;

import org.springframework.boot.SpringApplication;

public class LocalLookoutApplication {

    static void main(final String[] args) {
        SpringApplication.from(LookoutApplication::main)
                .withAdditionalProfiles("local")
                .with(LocalLookoutApplicationConfig.class)
                .run(args);
    }
}
