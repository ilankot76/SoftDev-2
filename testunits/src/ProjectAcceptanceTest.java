import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ProjectBridgeResolver.class)
class ProjectAcceptanceTest {
    private final ProjectBridge bridge;

    ProjectAcceptanceTest(ProjectBridge bridge) {
        this.bridge = bridge;
    }

    @Test
    void proposalsGetSeparateTrackingCodes() {
        var rides = new ProjectBridge.Proposal("Campus rides", "Match student car pools", 120,
                "Dana", "Levi", "dana@example.org", "0501234567", "Student Union");
        var books = new ProjectBridge.Proposal("Book exchange", "Share used textbooks", 90,
                "Noa", "Bar", "noa@example.org", "0507654321", "Campus Library");
        String ridesCode = bridge.submitConfirmedProposal(rides);
        String booksCode = bridge.submitConfirmedProposal(books);

        assertNotEquals(ridesCode, booksCode);
        assertTracks(ridesCode, rides.title());
        assertTracks(booksCode, books.title());
    }

    private void assertTracks(String code, String title) {
        assertTrue(hasText(code), "Missing tracking code for " + title);
        assertFalse(List.of("1001", "1002", "1003").contains(code), "Reused project code " + code);
        var project = bridge.findProject(code);
        assertNotNull(project, code);
        assertEquals(title, project.title());
        assertNotNull(project.status());
    }

    @Test
    void statusMatchesProjectCode() {
        assertEquals(ProjectBridge.Status.APPROVED, bridge.findProject("1001").status());
        assertEquals(ProjectBridge.Status.REJECTED, bridge.findProject("1002").status());
    }

    @Test
    void registeredPartnerBlocksThePair() {
        String registeredPartner = "222222226";
        var pair = List.of("123456782", registeredPartner);
        var result = bridge.register("1001", pair, "דוד כהן");

        assertFalse(result.accepted());
        assertEquals(ProjectBridge.Failure.STUDENT_ALREADY_REGISTERED, result.failure());
        assertTrue(hasText(result.message()), "Missing rejection reason");
        assertFalse(hasText(result.accessCode()));
        for (String student : pair) assertFalse(bridge.isRegistered("1001", student), student);
        assertTrue(bridge.isRegistered("1003", registeredPartner));
    }

    @Test
    void eligiblePairGetsProjectSiteAccess() {
        var pair = List.of("123456782", "111111118");
        var result = bridge.register("1001", pair, "דוד כהן");

        assertTrue(result.accepted(), result.message());
        assertTrue(hasText(result.accessCode()), "Missing site access code");
        assertEquals("1001", bridge.openProjectSite(result.accessCode()));
        for (String student : pair) assertTrue(bridge.isRegistered("1001", student), student);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
