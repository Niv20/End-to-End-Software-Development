package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Person;
import patmal.workshops.student.impl.repository.WorkshopRepository;

/**
 * The rules for a new person, used for instructors and for students alike:
 * an id and an e-mail can belong to only one person.
 */
@Component
class PersonValidator {

    private final WorkshopRepository repository;

    @Autowired
    PersonValidator(WorkshopRepository repository) {
        this.repository = repository;
    }

    void checkNewPerson(String id, String name, String email) {
        Checks.requireText(id, "id");
        Checks.requireText(name, "name");
        Checks.requireValidEmail(email);
        if (repository.findInstructor(id) != null) {
            throw new IllegalArgumentException("An instructor with id " + id + " already exists");
        }
        if (repository.findStudent(id) != null) {
            throw new IllegalArgumentException("A student with id " + id + " already exists");
        }
        checkEmailIsFree(email);
    }

    private void checkEmailIsFree(String email) {
        List<Person> persons = new ArrayList<>(repository.findAllInstructors());
        persons.addAll(repository.findAllStudents());
        for (Person person : persons) {
            if (Checks.sameText(person.getEmail(), email)) {
                throw new IllegalArgumentException("The e-mail " + email + " is already used by " + person.getId());
            }
        }
    }
}
