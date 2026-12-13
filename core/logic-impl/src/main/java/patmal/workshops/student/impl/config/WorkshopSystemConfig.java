package patmal.workshops.student.impl.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Tells the Spring container how to build the system: the facade and the managers are found in the
 * logic package, and the repository in the repository package.
 */
@Configuration
@ComponentScan({"patmal.workshops.student.impl.logic", "patmal.workshops.student.impl.repository"})
public class WorkshopSystemConfig {
}
