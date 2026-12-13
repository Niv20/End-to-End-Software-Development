package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.WorkshopImpl;
import patmal.workshops.student.impl.repository.WorkshopRepository;

@Component
class WorkshopManager {

    private static final Logger log = LogManager.getLogger(WorkshopManager.class);

    private final WorkshopRepository repository;

    @Autowired
    WorkshopManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    WorkshopImpl create(String name, String description) {
        try {
            checkNewName(name);
            WorkshopImpl workshop = new WorkshopImpl(repository.nextWorkshopId(), name, description);
            repository.saveWorkshop(workshop);
            log.info("Created workshop {} ({})", workshop.getId(), name);
            return workshop;
        } catch (IllegalArgumentException e) {
            log.warn("Workshop {} was not created: {}", name, e.getMessage());
            throw e;
        }
    }

    WorkshopImpl get(Integer id) {
        return repository.findWorkshop(id);
    }

    List<Workshop> getAll() {
        return new ArrayList<>(repository.findAllWorkshops());
    }

    // Finds our own object with the same id, so that we can update it
    WorkshopImpl find(Workshop workshop) {
        if (workshop == null) {
            throw new IllegalArgumentException("The workshop must not be null");
        }
        WorkshopImpl found = repository.findWorkshop(workshop.getId());
        if (found == null) {
            throw new IllegalArgumentException("There is no workshop with id " + workshop.getId());
        }
        return found;
    }

    private void checkNewName(String name) {
        Checks.requireText(name, "workshop name");
        for (WorkshopImpl existing : repository.findAllWorkshops()) {
            if (Checks.sameText(existing.getName(), name)) {
                throw new IllegalArgumentException("A workshop named " + existing.getName() + " already exists");
            }
        }
    }
}
