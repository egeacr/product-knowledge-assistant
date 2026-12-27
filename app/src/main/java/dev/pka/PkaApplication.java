package dev.pka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point.
 *
 * <p>{@code @SpringBootApplication} turns on three things:
 * <ul>
 *   <li>component scanning: finds classes annotated with {@code @Component/@Service/@Repository}
 *       in this package ({@code dev.pka}) and its sub-packages,</li>
 *   <li>auto-configuration: sets up Tomcat, Jackson, etc. based on the dependencies in pom.xml,</li>
 *   <li>configuration: this class itself can declare {@code @Bean} methods.</li>
 * </ul>
 * Read docs/lessons/01-from-new-to-spring-di.md for what happens behind the scenes.
 *
 * <p>{@code @ConfigurationPropertiesScan} finds {@code @ConfigurationProperties} records (week 3, T3.2).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PkaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PkaApplication.class, args);
    }
}
