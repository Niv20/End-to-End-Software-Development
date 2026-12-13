package patmal.workshops.student.impl.repository;

import java.util.List;

import patmal.workshops.student.impl.model.InstructorImpl;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;
import patmal.workshops.student.impl.model.WorkshopImpl;

/**
 * Stores and finds all the data of the system, and hands out the ids of the workshops and the teams.
 * The managers keep no data of their own: they work only through this interface.
 * <p>
 * A find method returns null when there is nothing with the given id. The findAll methods return
 * a new list, in the order the objects were saved.
 */
public interface WorkshopRepository {

    void saveInstructor(InstructorImpl instructor);

    InstructorImpl findInstructor(String id);

    List<InstructorImpl> findAllInstructors();

    void saveStudent(StudentImpl student);

    StudentImpl findStudent(String id);

    List<StudentImpl> findAllStudents();

    // Every call uses up an id, so call it only when the workshop is valid
    int nextWorkshopId();

    void saveWorkshop(WorkshopImpl workshop);

    WorkshopImpl findWorkshop(Integer id);

    List<WorkshopImpl> findAllWorkshops();

    // Every call uses up an id, so call it only when the team is valid
    int nextTeamId();

    void saveTeam(TeamImpl team);

    TeamImpl findTeam(Integer id);

    List<TeamImpl> findAllTeams();
}
