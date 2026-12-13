package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.repository.WorkshopRepository;

@Component
class StudentManager {

    private static final Logger log = LogManager.getLogger(StudentManager.class);

    private final WorkshopRepository repository;
    private final PersonValidator personValidator;

    @Autowired
    StudentManager(WorkshopRepository repository, PersonValidator personValidator) {
        this.repository = repository;
        this.personValidator = personValidator;
    }

    StudentImpl create(String id, String name, String email) {
        try {
            personValidator.checkNewPerson(id, name, email);
            StudentImpl student = new StudentImpl(id, name, email);
            repository.saveStudent(student);
            log.info("Created student {} ({})", id, name);
            return student;
        } catch (IllegalArgumentException e) {
            log.warn("Student {} was not created: {}", id, e.getMessage());
            throw e;
        }
    }

    StudentImpl get(String id) {
        return repository.findStudent(id);
    }

    List<Student> getAll() {
        return new ArrayList<>(repository.findAllStudents());
    }

    List<Student> getFree() {
        List<Student> freeStudents = new ArrayList<>();
        for (StudentImpl student : repository.findAllStudents()) {
            if (!student.hasTeam()) {
                freeStudents.add(student);
            }
        }
        return freeStudents;
    }
}
