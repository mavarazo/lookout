package io.github.mavarazo.lookout.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "io.github.mavarazo.lookout")
@EntityScan(basePackages = "io.github.mavarazo.lookout")
public class DataConfig {}
