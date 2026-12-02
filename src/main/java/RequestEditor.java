import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * A minimal HTTP request editor panel.
 *
 * <p>It exposes a request method selector (GET/POST) and a URL text field.
 * The panel only edits request data; no network request is sent.</p>
 */
public class RequestEditor extends JPanel {
    public static final String[] METHODS = {"GET", "POST"};
    public static final String DEFAULT_METHOD = "GET";
    public static final String DEFAULT_URL = "";

    private final JComboBox<String> methodSelector;
    private final JTextField urlField;
    private final JButton clearUrlButton;

    public RequestEditor() {
        super(new BorderLayout(8, 8));

        methodSelector = new JComboBox<>(METHODS);
        methodSelector.setName("methodSelector");
        methodSelector.setSelectedItem(DEFAULT_METHOD);

        urlField = new JTextField(DEFAULT_URL);
        urlField.setName("urlField");
        urlField.setColumns(28);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.anchor = GridBagConstraints.WEST;

        constraints.gridx = 0;
        constraints.gridy = 0;
        form.add(new JLabel("Method:"), constraints);

        constraints.gridx = 1;
        constraints.gridy = 0;
        form.add(methodSelector, constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        form.add(new JLabel("URL:"), constraints);

        constraints.gridx = 1;
        constraints.gridy = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        form.add(urlField, constraints);

        clearUrlButton = new JButton("Clear URL");
        clearUrlButton.setName("clearUrlButton");
        clearUrlButton.addActionListener(event -> urlField.setText(DEFAULT_URL));

        constraints.gridx = 1;
        constraints.gridy = 2;
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0.0;
        constraints.anchor = GridBagConstraints.EAST;
        form.add(clearUrlButton, constraints);

        add(form, BorderLayout.CENTER);
    }

    /** Returns the currently selected HTTP request method, e.g. "GET". */
    public String getMethod() {
        Object selected = methodSelector.getSelectedItem();
        return selected == null ? DEFAULT_METHOD : selected.toString();
    }

    /** Sets the request method; unknown values fall back to the default GET. */
    public void setMethod(String method) {
        if (method == null || !isValidMethod(method)) {
            methodSelector.setSelectedItem(DEFAULT_METHOD);
            return;
        }
        methodSelector.setSelectedItem(method);
    }

    /** Returns the currently edited URL, empty by default. */
    public String getUrl() {
        return urlField.getText();
    }

    /** Sets the URL text; a null value is treated as an empty URL. */
    public void setUrl(String url) {
        urlField.setText(url == null ? DEFAULT_URL : url);
    }

    /** Clears the URL field only; the selected request method is kept. */
    public void clearUrl() {
        urlField.setText(DEFAULT_URL);
    }

    /** Returns the Clear URL button so callers can trigger it directly. */
    public JButton getClearUrlButton() {
        return clearUrlButton;
    }

    private static boolean isValidMethod(String method) {
        for (String candidate : METHODS) {
            if (candidate.equalsIgnoreCase(method)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Entry point that shows the editor in a plain JFrame.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("HTTP Request Editor");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new RequestEditor());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
