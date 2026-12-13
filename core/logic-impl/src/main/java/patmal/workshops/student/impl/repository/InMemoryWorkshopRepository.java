package patmal.workshops.student.impl.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PreDestroy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;

import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

/**
 * Keeps the data in maps, as long as the program runs.
 */
@Repository
class InMemoryWorkshopRepository implements WorkshopRepository {

    private static final Logger log = LogManager.getLogger(InMemoryWorkshopRepository.class);

    // LinkedHashMap keeps the objects in the order they were saved
    private final Map<String, InstructorImpl> instructors = new LinkedHashMap<>();
    private final Map<String, StudentImpl> students = new LinkedHashMap<>();
    private final Map<Integer, WorkshopImpl> workshops = new LinkedHashMap<>();
    private final Map<Integer, TeamImpl> teams = new LinkedHashMap<>();

    // The last ids that were handed out
    private int lastWorkshopId;
    private int lastTeamId;

    // Called by Spring when the container closes
    @PreDestroy
    void logSize() {
        log.info("Closing with {} students, {} teams and {} workshops", students.size(), teams.size(), workshops.size());
    }

    @Override
    public void saveInstructor(InstructorImpl instructor) {
        instructors.put(instructor.getId(), instructor);
    }

    @Override
    public InstructorImpl findInstructor(String id) {
        return instructors.get(id);
    }

    @Override
    public List<InstructorImpl> findAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    @Override
    public void saveStudent(StudentImpl student) {
        students.put(student.getId(), student);
    }

    @Override
    public StudentImpl findStudent(String id) {
        return students.get(id);
    }

    @Override
    public List<StudentImpl> findAllStudents() {
        return new ArrayList<>(students.values());
    }

    @Override
    public int nextWorkshopId() {
        lastWorkshopId++;
        return lastWorkshopId;
    }

    @Override
    public void saveWorkshop(WorkshopImpl workshop) {
        workshops.put(workshop.getId(), workshop);
    }

    @Override
    public WorkshopImpl findWorkshop(Integer id) {
        return workshops.get(id);
    }

    @Override
    public List<WorkshopImpl> findAllWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public int nextTeamId() {
        lastTeamId++;
        return lastTeamId;
    }

    @Override
    public void saveTeam(TeamImpl team) {
        teams.put(team.getId(), team);
    }

    @Override
    public TeamImpl findTeam(Integer id) {
        return teams.get(id);
    }

    @Override
    public List<TeamImpl> findAllTeams() {
        return new ArrayList<>(teams.values());
    }
}
