package posttester;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class RequestEditor extends JPanel {
    private final JComboBox<String> methodSelector = new JComboBox<>(new String[] {"GET", "POST"});
    private final JTextField urlField = new JTextField(30);

    public RequestEditor() {
        super(new GridBagLayout());

        JLabel methodLabel = new JLabel("Method:");
        methodLabel.setLabelFor(methodSelector);
        JLabel urlLabel = new JLabel("URL:");
        urlLabel.setLabelFor(urlField);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.insets = new Insets(4, 4, 4, 4);
        add(methodLabel, constraints);
        add(methodSelector, constraints);
        add(urlLabel, constraints);

        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        add(urlField, constraints);

        JButton clearUrlButton = new JButton("Clear URL");
        clearUrlButton.addActionListener(event -> urlField.setText(""));
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0.0;
        add(clearUrlButton, constraints);
    }

    public String getMethod() {
        return (String) methodSelector.getSelectedItem();
    }

    public String getUrl() {
        return urlField.getText();
    }
}
