package patmal.workshops.student.impl;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.config.WorkshopSystemConfig;

/**
 * The bridge for code that does not know Spring, like the tester. Every call starts a new
 * container, so every system that is returned is empty and has its own data.
 */
public final class WorkshopSystemFactory {

    private WorkshopSystemFactory() {
    }

    public static WorkshopSystem create() {
        // The container is not closed here: it has to live as long as the system that is returned.
        // It holds no files or threads, so it is simply garbage collected together with the system.
        ApplicationContext context = new AnnotationConfigApplicationContext(WorkshopSystemConfig.class);
        return context.getBean(WorkshopSystem.class);
    }
}
