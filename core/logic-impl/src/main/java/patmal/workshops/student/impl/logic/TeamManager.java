package patmal.workshops.student.impl.logic;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import patmal.workshops.api.model.Student;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Workshop;
import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;
import patmal.workshops.student.impl.repository.WorkshopRepository;

/**
 * Creates the teams and checks their rules. The limits on the size of a team and on the students
 * of an instructor are settings, read from application.properties.
 */
@Component
class TeamManager {

    private static final Logger log = LogManager.getLogger(TeamManager.class);

    private final WorkshopRepository repository;
    private final WorkshopManager workshopManager;

    private final int minTeamSize;
    private final int maxTeamSize;
    private final int maxStudentsPerInstructor;

    @Autowired
    TeamManager(WorkshopRepository repository, WorkshopManager workshopManager,
                @Value("${team.min-students:1}") int minTeamSize,
                @Value("${team.max-students:3}") int maxTeamSize,
                @Value("${instructor.max-students:5}") int maxStudentsPerInstructor) {
        this.repository = repository;
        this.workshopManager = workshopManager;
        this.minTeamSize = minTeamSize;
        this.maxTeamSize = maxTeamSize;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
    }

    // Called by Spring after the settings were injected. Settings that make no sense stop the container.
    @PostConstruct
    void checkSettings() {
        if (minTeamSize <= 0 || maxTeamSize < minTeamSize || maxStudentsPerInstructor < maxTeamSize) {
            throw new IllegalStateException("The settings must keep 0 < team.min-students <= team.max-students"
                    + " <= instructor.max-students, but they are " + minTeamSize + ", " + maxTeamSize
                    + " and " + maxStudentsPerInstructor);
        }
        log.info("Settings: a team has {} to {} students, an instructor has at most {} students",
                minTeamSize, maxTeamSize, maxStudentsPerInstructor);
    }

    // All the rules are checked first. Nothing is changed until we know that the whole team is valid.
    TeamImpl create(String name, Workshop workshop, List<String> members) {
        try {
            WorkshopImpl teamWorkshop = workshopManager.find(workshop);
            checkHasInstructor(teamWorkshop);
            checkNewName(name);
            checkTeamSize(members);
            List<StudentImpl> students = findMembers(members);
            checkInstructorLimit(teamWorkshop, students.size());
            TeamImpl team = saveTeam(name, teamWorkshop, students);
            log.info("Created team {} ({}) in workshop {} with students {}",
                    team.getId(), name, teamWorkshop.getId(), members);
            return team;
        } catch (IllegalArgumentException e) {
            log.warn("Team {} was not created: {}", name, e.getMessage());
            throw e;
        }
    }

    TeamImpl get(Integer id) {
        return repository.findTeam(id);
    }

    List<Team> getAll() {
        return new ArrayList<>(repository.findAllTeams());
    }

    List<Team> getTeamsOfWorkshop(Integer workshopId) {
        List<Team> result = new ArrayList<>();
        for (TeamImpl team : repository.findAllTeams()) {
            if (team.getWorkshop().getId().equals(workshopId)) {
                result.add(team);
            }
        }
        return result;
    }

    List<Student> getStudentsOfWorkshop(Integer workshopId) {
        List<Student> result = new ArrayList<>();
        for (Team team : getTeamsOfWorkshop(workshopId)) {
            result.addAll(team.getStudents());
        }
        return result;
    }

    // The students of all the workshops of the instructor
    List<Student> getStudentsOfInstructor(String instructorId) {
        List<Student> result = new ArrayList<>();
        InstructorImpl instructor = repository.findInstructor(instructorId);
        if (instructor == null) {
            return result;
        }
        for (Workshop workshop : instructor.getWorkshops()) {
            result.addAll(getStudentsOfWorkshop(workshop.getId()));
        }
        return result;
    }

    private void checkHasInstructor(WorkshopImpl workshop) {
        if (workshop.getInstructor() == null) {
            throw new IllegalArgumentException("Workshop " + workshop.getId() + " has no instructor yet");
        }
    }

    private void checkNewName(String name) {
        Checks.requireText(name, "team name");
        for (TeamImpl existing : repository.findAllTeams()) {
            if (Checks.sameText(existing.getName(), name)) {
                throw new IllegalArgumentException("A team named " + existing.getName() + " already exists");
            }
        }
    }

    private void checkTeamSize(List<String> members) {
        int size = members == null ? 0 : members.size();
        if (size < minTeamSize || size > maxTeamSize) {
            throw new IllegalArgumentException("A team must have " + minTeamSize + " to " + maxTeamSize
                    + " students, but this one has " + size);
        }
    }

    private List<StudentImpl> findMembers(List<String> members) {
        List<StudentImpl> students = new ArrayList<>();
        for (String studentId : members) {
            StudentImpl student = repository.findStudent(studentId);
            if (student == null) {
                throw new IllegalArgumentException("There is no student with id " + studentId);
            }
            if (student.hasTeam()) {
                throw new IllegalArgumentException("Student " + studentId + " is already in team " + student.getTeamName());
            }
            if (students.contains(student)) {
                throw new IllegalArgumentException("Student " + studentId + " is listed more than once");
            }
            students.add(student);
        }
        return students;
    }

    private void checkInstructorLimit(WorkshopImpl workshop, int newStudents) {
        String instructorId = workshop.getInstructor().getId();
        int students = getStudentsOfInstructor(instructorId).size();
        if (students + newStudents > maxStudentsPerInstructor) {
            throw new IllegalArgumentException("Instructor " + instructorId + " already has " + students
                    + " students and can have at most " + maxStudentsPerInstructor);
        }
    }

    // The team is valid, so only now it takes an id. Both sides of the relation are updated.
    private TeamImpl saveTeam(String name, WorkshopImpl workshop, List<StudentImpl> students) {
        TeamImpl team = new TeamImpl(repository.nextTeamId(), name, workshop);
        for (StudentImpl student : students) {
            team.addStudent(student);
            student.setTeam(team);
        }
        repository.saveTeam(team);
        return team;
    }
}
