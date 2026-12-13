package patmal.workshops.student.impl.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Tells the Spring container how to build the system: the facade and the managers are found in the
 * logic package, the repository in the repository package, and the settings in application.properties.
 */
@Configuration
@ComponentScan({"patmal.workshops.student.impl.logic", "patmal.workshops.student.impl.repository"})
@PropertySource("classpath:application.properties")
public class WorkshopSystemConfig {
}
