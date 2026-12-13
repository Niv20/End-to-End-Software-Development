package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;
import patmal.workshops.student.impl.repository.WorkshopRepository;

@Component
class InstructorManager {

    private static final Logger log = LogManager.getLogger(InstructorManager.class);

    private final WorkshopRepository repository;
    private final PersonValidator personValidator;
    private final WorkshopManager workshopManager;

    @Autowired
    InstructorManager(WorkshopRepository repository, PersonValidator personValidator, WorkshopManager workshopManager) {
        this.repository = repository;
        this.personValidator = personValidator;
        this.workshopManager = workshopManager;
    }

    InstructorImpl create(String id, String name, String email) {
        try {
            personValidator.checkNewPerson(id, name, email);
            InstructorImpl instructor = new InstructorImpl(id, name, email);
            repository.saveInstructor(instructor);
            log.info("Created instructor {} ({})", id, name);
            return instructor;
        } catch (IllegalArgumentException e) {
            log.warn("Instructor {} was not created: {}", id, e.getMessage());
            throw e;
        }
    }

    InstructorImpl get(String id) {
        return repository.findInstructor(id);
    }

    List<Instructor> getAll() {
        return new ArrayList<>(repository.findAllInstructors());
    }

    void assignWorkshop(Instructor instructor, Workshop workshop) {
        try {
            InstructorImpl newInstructor = find(instructor);
            WorkshopImpl workshopToAssign = workshopManager.find(workshop);
            assign(newInstructor, workshopToAssign);
            log.info("Workshop {} is taught by instructor {}", workshopToAssign.getId(), newInstructor.getId());
        } catch (IllegalArgumentException e) {
            log.warn("Workshop was not associated with an instructor: {}", e.getMessage());
            throw e;
        }
    }

    // Finds our own object with the same id, so that we can update it
    private InstructorImpl find(Instructor instructor) {
        if (instructor == null) {
            throw new IllegalArgumentException("The instructor must not be null");
        }
        InstructorImpl found = repository.findInstructor(instructor.getId());
        if (found == null) {
            throw new IllegalArgumentException("There is no instructor with id " + instructor.getId());
        }
        return found;
    }

    private void assign(InstructorImpl instructor, WorkshopImpl workshop) {
        Instructor previousInstructor = workshop.getInstructor();
        // Already associated with this instructor - nothing to change
        // (otherwise the workshop would move to the end of the instructor's list)
        if (instructor.equals(previousInstructor)) {
            return;
        }

        // A workshop has only one instructor, so remove it from its previous instructor (if it had one)
        if (previousInstructor != null) {
            repository.findInstructor(previousInstructor.getId()).removeWorkshop(workshop);
        }

        // Update both sides of the relation
        workshop.setInstructor(instructor);
        instructor.addWorkshop(workshop);
    }
}
