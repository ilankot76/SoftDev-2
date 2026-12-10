import java.util.List;

public interface ProjectBridge {
    enum Status { UNDER_REVIEW, APPROVED, REJECTED, IN_PROGRESS }
    enum Failure { STUDENT_ALREADY_REGISTERED , mentor_overloaded}

    record Proposal(String title, String description, int hours, String firstName,
                    String lastName, String email, String phone, String organization) {}

    record Project(String title, Status status) {}

    // On rejection, message is the explanation shown to the student.
    record Registration(boolean accepted, String accessCode, Failure failure, String message) {}

    String submitConfirmedProposal(Proposal proposal);
    Project findProject(String projectCode);
    Registration register(String projectCode, List<String> studentIds, String supervisor);
    boolean isRegistered(String projectCode, String studentId);

    /** Opens the project site using the access code and reads the project code shown there. */
    String openProjectSite(String accessCode);
}
