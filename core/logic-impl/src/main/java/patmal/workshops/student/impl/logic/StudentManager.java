package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.repository.WorkshopRepository;

class StudentManager {

    private final WorkshopRepository repository;

    StudentManager(WorkshopRepository repository) {
        this.repository = repository;
    }

    StudentImpl create(String id, String name, String email) {
        StudentImpl student = new StudentImpl(id, name, email);
        repository.saveStudent(student);
        return student;
    }

    boolean exists(String id) {
        return repository.findStudent(id) != null;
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
