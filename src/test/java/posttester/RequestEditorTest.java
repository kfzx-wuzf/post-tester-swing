package posttester;

import java.awt.Component;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public final class RequestEditorTest {
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingUtilities.invokeAndWait(() -> {
            testDefaults();
            testEditedRequest();
        });
        System.out.println("RequestEditorTest passed");
    }

    private static void testDefaults() {
        RequestEditor editor = new RequestEditor();
        assertEquals("GET", editor.getMethod(), "default method");
        assertEquals("", editor.getUrl(), "default URL");
    }

    private static void testEditedRequest() {
        RequestEditor editor = new RequestEditor();
        JComboBox<?> methodSelector = findControl(editor, JComboBox.class);
        JTextField urlField = findControl(editor, JTextField.class);
        String url = "https://example.test/path?q=value";

        methodSelector.setSelectedItem("POST");
        urlField.setText(url);

        assertEquals("POST", editor.getMethod(), "edited method");
        assertEquals(url, editor.getUrl(), "edited URL");

        JButton clearUrlButton = findControl(editor, JButton.class);
        assertEquals("Clear URL", clearUrlButton.getText(), "clear button label");
        clearUrlButton.doClick(0);

        assertEquals("", editor.getUrl(), "URL after clearing");
        assertEquals("POST", editor.getMethod(), "method after clearing");
    }

    private static <T extends Component> T findControl(RequestEditor editor, Class<T> type) {
        for (Component component : editor.getComponents()) {
            if (type.isInstance(component)) {
                return type.cast(component);
            }
        }
        throw new AssertionError("Missing control: " + type.getSimpleName());
    }

    private static void assertEquals(String expected, String actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(description + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }
}
