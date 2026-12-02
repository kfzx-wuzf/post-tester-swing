import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Offline automated tests for {@link RequestEditor}.
 *
 * <p>Only the lightweight {@link JPanel} editor is constructed on the Event
 * Dispatch Thread; no window is shown and no network access happens, so the
 * tests run headless in isolated/CI containers.</p>
 *
 * <p>This is a standalone {@code *Test} class with its own {@link #main}
 * entry point: it needs only a standard JDK (no third-party test framework)
 * and exits with a non-zero status on failure.</p>
 */
public class RequestEditorTest {

    private int passed;

    public static void main(String[] args) throws Exception {
        RequestEditorTest test = new RequestEditorTest();
        test.runAll();
        System.out.println("RequestEditorTest: " + test.passed + " test(s) passed.");
    }

    private void runAll() throws Exception {
        defaultsToGetMethodAndEmptyUrl();
        readsBackEditedPostMethodAndUrl();
        exposesStandardSwingComponents();
        supportsSetUrlNullAsEmpty();
        clearUrlButtonClearsUrlAndKeepsMethod();
    }

    /** Runs {@code action} on the Event Dispatch Thread and rethrows failures. */
    private static void onEdt(EdtAction action) throws Exception {
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }

    private interface EdtAction extends Runnable {
        @Override
        void run();
    }

    private void defaultsToGetMethodAndEmptyUrl() throws Exception {
        AtomicReference<RequestEditor> holder = new AtomicReference<>();
        onEdt(() -> holder.set(new RequestEditor()));
        RequestEditor editor = holder.get();

        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> url = new AtomicReference<>();
        onEdt(() -> {
            method.set(editor.getMethod());
            url.set(editor.getUrl());
        });

        assertEquals("GET", method.get(), "default method");
        assertEquals("", url.get(), "default url");
        passed++;
        System.out.println("PASS defaultsToGetMethodAndEmptyUrl");
    }

    private void readsBackEditedPostMethodAndUrl() throws Exception {
        AtomicReference<RequestEditor> holder = new AtomicReference<>();
        onEdt(() -> holder.set(new RequestEditor()));
        RequestEditor editor = holder.get();

        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> url = new AtomicReference<>();
        onEdt(() -> {
            editor.setMethod("POST");
            editor.setUrl("https://example.com/api/items");
            method.set(editor.getMethod());
            url.set(editor.getUrl());
        });

        assertEquals("POST", method.get(), "edited method read back");
        assertEquals("https://example.com/api/items", url.get(), "edited url read back");
        passed++;
        System.out.println("PASS readsBackEditedPostMethodAndUrl");
    }

    private void exposesStandardSwingComponents() throws Exception {
        AtomicReference<RequestEditor> editorRef = new AtomicReference<>();
        onEdt(() -> editorRef.set(new RequestEditor()));
        RequestEditor editor = editorRef.get();

        AtomicReference<Boolean> isPanel = new AtomicReference<>();
        AtomicReference<String> methodSelectorName = new AtomicReference<>();
        AtomicReference<String> urlFieldName = new AtomicReference<>();
        onEdt(() -> {
            isPanel.set(editor instanceof JPanel);
            JComboBox<?> methodSelector = findNamed(editor, JComboBox.class, "methodSelector");
            JTextField urlField = findNamed(editor, JTextField.class, "urlField");
            methodSelectorName.set(methodSelector == null ? null : methodSelector.getName());
            urlFieldName.set(urlField == null ? null : urlField.getName());
        });

        assertTrue(isPanel.get(), "editor must be a lightweight JPanel");
        assertEquals("methodSelector", methodSelectorName.get(), "method selector name");
        assertEquals("urlField", urlFieldName.get(), "url field name");
        passed++;
        System.out.println("PASS exposesStandardSwingComponents");
    }

    private void supportsSetUrlNullAsEmpty() throws Exception {
        AtomicReference<RequestEditor> holder = new AtomicReference<>();
        onEdt(() -> holder.set(new RequestEditor()));
        RequestEditor editor = holder.get();

        AtomicReference<String> url = new AtomicReference<>();
        onEdt(() -> {
            editor.setUrl("http://localhost/");
            editor.setUrl(null);
            url.set(editor.getUrl());
        });

        assertEquals("", url.get(), "null url treated as empty");
        passed++;
        System.out.println("PASS supportsSetUrlNullAsEmpty");
    }

    private void clearUrlButtonClearsUrlAndKeepsMethod() throws Exception {
        AtomicReference<RequestEditor> holder = new AtomicReference<>();
        onEdt(() -> holder.set(new RequestEditor()));
        RequestEditor editor = holder.get();

        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> url = new AtomicReference<>();
        onEdt(() -> {
            editor.setMethod("POST");
            editor.setUrl("https://example.com/keep-me");

            // Click the real Clear URL button.
            JButton clearButton = editor.getClearUrlButton();
            clearButton.doClick();

            method.set(editor.getMethod());
            url.set(editor.getUrl());
        });

        assertEquals("", url.get(), "url cleared by button click");
        assertEquals("POST", method.get(), "method kept after clearing url");
        passed++;
        System.out.println("PASS clearUrlButtonClearsUrlAndKeepsMethod");
    }

    @SuppressWarnings("unchecked")
    private static <T> T findNamed(Container root, Class<T> type, String name) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child) && name.equals(child.getName())) {
                return (T) child;
            }
            if (child instanceof Container) {
                T found = findNamed((Container) child, type, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
}
