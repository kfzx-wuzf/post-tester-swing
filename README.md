# post-tester-swing

A minimal Swing HTTP request editor. Select GET or POST and enter a URL. The editor starts with GET and an empty URL and does not send any network requests.

## Build and run

Use JDK 17. No external dependencies or build tools are required. Run these commands from the repository root:

```sh
javac --release 17 -d out/main src/main/java/posttester/*.java
java -cp out/main posttester.Main
```

The application requires a graphical desktop to open the window.

## Test

After compiling the application as shown above, run:

```sh
javac --release 17 -cp out/main -d out/test src/test/java/posttester/RequestEditorTest.java
java -Djava.awt.headless=true -cp out/main:out/test posttester.RequestEditorTest
```

On Windows, use `-cp "out/main;out/test"` in the `java` command.
The standalone test runs offline without a display. It checks the default GET and empty URL and verifies that the editor reads back POST and the entered URL after the controls are changed on the Swing event dispatch thread.
