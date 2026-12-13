package patmal.workshops.student.impl.logic;

import java.io.File;
import java.util.List;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.repository.InMemoryWorkshopRepository;
import patmal.workshops.student.impl.repository.WorkshopRepository;

/**
 * The implementation of WorkshopSystem. It holds no rules and no data: every call is passed to
 * the manager of its area (instructors, students, workshops, teams, export and import). The managers
 * check the rules, log what they do and keep the data in the repository.
 * <p>
 * An invalid operation throws IllegalArgumentException and leaves the system unchanged.
 * Person ids and e-mails, workshop names and team names are unique (an id belongs to a student
 * or to an instructor, not to both). Names and e-mails are compared ignoring case and the
 * spaces at the start and the end.
 */
public class WorkshopSystemImpl implements WorkshopSystem {

    private final WorkshopRepository repository = new InMemoryWorkshopRepository();
    private final PersonValidator personValidator = new PersonValidator(repository);
    private final WorkshopManager workshopManager = new WorkshopManager(repository);
    private final InstructorManager instructorManager = new InstructorManager(repository, personValidator, workshopManager);
    private final StudentManager studentManager = new StudentManager(repository, personValidator);
    private final TeamManager teamManager = new TeamManager(repository, workshopManager);
    private final JsonExportManager jsonExportManager = new JsonExportManager(instructorManager, studentManager, teamManager);
    private final CsvImportManager csvImportManager = new CsvImportManager(studentManager);

    @Override
    public Instructor createInstructor(String id, String name, String email) {
        return instructorManager.create(id, name, email);
    }

    @Override
    public Student createStudent(String id, String name, String email) {
        return studentManager.create(id, name, email);
    }

    @Override
    public Workshop createWorkshop(String name, String description) {
        return workshopManager.create(name, description);
    }

    @Override
    public void associateWorkshopWithInstructor(Instructor instructor, Workshop workshop) {
        instructorManager.assignWorkshop(instructor, workshop);
    }

    @Override
    public Team createTeam(String name, Workshop workshop, List<String> members) {
        return teamManager.create(name, workshop, members);
    }

    @Override
    public List<Instructor> getInstructors() {
        return instructorManager.getAll();
    }

    @Override
    public Instructor getInstructor(String id) {
        return instructorManager.get(id);
    }

    @Override
    public List<Student> getStudents() {
        return studentManager.getAll();
    }

    @Override
    public Student getStudent(String id) {
        return studentManager.get(id);
    }

    @Override
    public List<Workshop> getWorkshops() {
        return workshopManager.getAll();
    }

    @Override
    public Workshop getWorkshop(Integer id) {
        return workshopManager.get(id);
    }

    @Override
    public List<Team> getTeams() {
        return teamManager.getAll();
    }

    @Override
    public Team getTeam(Integer id) {
        return teamManager.get(id);
    }

    @Override
    public List<Student> getFreeStudents() {
        return studentManager.getFree();
    }

    @Override
    public List<Student> getStudentsOfInstructor(String instructorId) {
        return teamManager.getStudentsOfInstructor(instructorId);
    }

    @Override
    public List<Student> getStudentsOfWorkshop(Integer workshopId) {
        return teamManager.getStudentsOfWorkshop(workshopId);
    }

    @Override
    public void exportInstructorsDataToJson(File targetFileName) {
        jsonExportManager.exportInstructors(targetFileName);
    }

    @Override
    public void exportStudentsDataToJson(File targetFileName) {
        jsonExportManager.exportStudents(targetFileName);
    }

    @Override
    public void exportTeamsDataToJson(File targetFileName) {
        jsonExportManager.exportTeams(targetFileName);
    }

    @Override
    public List<Student> importStudentDataFromFile(File source) {
        return csvImportManager.importStudents(source);
    }
}
