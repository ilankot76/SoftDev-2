# SE271 acceptance tests

The four JUnit tests cover proposal tracking, status lookup, rejected pairs and successful registration. Each test gets a fresh bridge.

## Run the tests

In VS Code, open the repository or `testunits`. Open `ProjectAcceptanceTest.java` and click the green triangle beside the class to run the suite.

From PowerShell at the repository root, use JDK 17 or later and the included JUnit JAR:

```powershell
cd testunits
$junit = 'lib/junit-platform-console-standalone-1.14.5.jar'
$classes = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid()))
$sources = (Get-ChildItem src -Filter '*.java').FullName
javac --release 17 -encoding UTF-8 -cp $junit -d $classes.FullName $sources
if ($LASTEXITCODE -eq 0) {
    java -jar $junit execute --class-path $classes.FullName --select-class ProjectAcceptanceTest --fail-if-no-tests
}
```

## Run against the real system

Implement `ProjectBridge` in a public class with a public no-argument constructor. Prepare the same data for each test:

- Project 1001 is approved with two places available. Project 1002 is rejected.
- Third-year students 123456782 and 111111118 are free. Student 222222226 is also in year three and already registered on 1003.
- דוד כהן agreed to supervise 1001 and currently supervises two projects.

The bridge reads the project status, memberships, rejection message and site identity from the system. Compile the adapter, put it and its dependencies on the runtime classpath, and select it with `project.bridge`. For an adapter named `RealProjectBridge` in the same classes directory:

```powershell
java '-Dproject.bridge=RealProjectBridge' -jar $junit execute --class-path $classes.FullName --select-class ProjectAcceptanceTest --fail-if-no-tests
```

JUnit injects the selected bridge without recompiling the tests. By default it uses the in-memory stub. A passing stub run checks the test setup. Run against the real system to verify its behavior.
