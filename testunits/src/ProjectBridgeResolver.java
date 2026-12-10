import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/** JUnit calls this extension to supply a fresh bridge to each test constructor. */
public class ProjectBridgeResolver implements ParameterResolver {
    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == ProjectBridge.class;
    }

    @Override
    public ProjectBridge resolveParameter(ParameterContext parameter, ExtensionContext context) {
        String className = System.getProperty("project.bridge", StubProjectBridge.class.getName());
        try {
            return Class.forName(className).asSubclass(ProjectBridge.class).getConstructor().newInstance();
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new ParameterResolutionException("Could not create project bridge: " + className, e);
        }
    }
}
