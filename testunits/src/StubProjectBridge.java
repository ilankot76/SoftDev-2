import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** In-memory fixture for the four selected acceptance scenarios. */
public class StubProjectBridge implements ProjectBridge {
    private final Map<String, Project> projects = new HashMap<>(Map.of(
            "1001", new Project("Campus planner", Status.APPROVED),
            "1002", new Project("Library map", Status.REJECTED),
            "1003", new Project("Study groups", Status.IN_PROGRESS)));
    private final Map<String, String> projectByStudent = new HashMap<>(Map.of("222222226", "1003"));
    private final Map<String, String> projectByAccessCode = new HashMap<>();
    private int nextProjectCode = 1004;

    @Override
    public String submitConfirmedProposal(Proposal proposal) {
        String code = Integer.toString(nextProjectCode++);
        projects.put(code, new Project(proposal.title(), Status.UNDER_REVIEW));
        return code;
    }

    @Override
    public Project findProject(String projectCode) {
        return projects.get(projectCode);
    }

    @Override
    public Registration register(String projectCode, List<String> studentIds, String supervisor) {
        // Only these two pairs and this consenting supervisor are prepared for registration.
        Set<String> students = Set.copyOf(studentIds);
        boolean preparedPair = studentIds.size() == 2
                && (students.equals(Set.of("123456782", "111111118"))
                || students.equals(Set.of("123456782", "222222226")));
        if (!"1001".equals(projectCode) || !"דוד כהן".equals(supervisor) || !preparedPair) {
            throw new UnsupportedOperationException("This registration scenario is outside the stub fixture.");
        }
        for (String student : studentIds) {
            if (projectByStudent.containsKey(student)) {
                return new Registration(false, null, Failure.STUDENT_ALREADY_REGISTERED,
                        "אחד המשתתפים כבר רשום לפרויקט אחר.");
            }
        }
        for (String student : studentIds) {
            projectByStudent.put(student, projectCode);
        }
        String accessCode = "SITE-" + projectCode;
        projectByAccessCode.put(accessCode, projectCode);
        return new Registration(true, accessCode, null, null);
    }

    @Override
    public boolean isRegistered(String projectCode, String studentId) {
        return projectCode.equals(projectByStudent.get(studentId));
    }

    @Override
    public String openProjectSite(String accessCode) {
        return projectByAccessCode.get(accessCode);
    }
}
