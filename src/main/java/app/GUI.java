
package app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

/*
#####################################################################
### Denne del er 100% lavet med AI, for at fokuere på det vigtige ###
#####################################################################
*/

public class GUI extends JFrame {

    private RSAKeys keys;
    private int[] encrypted;

    private final JTextArea aliceMessage = new JTextArea();
    private final JTextArea aliceEncrypted = new JTextArea();
    private final JTextArea evaMessage = new JTextArea();
    private final JTextArea bobMessage = new JTextArea();
    private final JTextArea bobKeys = new JTextArea();

    private final JLabel publicKey = new JLabel("No public key");
    private final JLabel status = new JLabel("Generate keys to begin");

    private final JButton sendButton = new JButton("Encrypt & Send");
    private final JButton decryptButton = new JButton("Decrypt");

    public GUI() {
        setTitle("RSA Secret Messenger");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("RSA Secret Messenger");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        root.add(title, BorderLayout.NORTH);

        JPanel panels = new JPanel(new GridLayout(1, 3, 15, 0));

        panels.add(createAlicePanel());
        panels.add(createEvaPanel());
        panels.add(createBobPanel());

        root.add(panels, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);

        sendButton.setEnabled(false);
        decryptButton.setEnabled(false);

        add(root);
    }

    private JPanel createAlicePanel() {
        JPanel panel = createPanel("Alice - Sender");

        panel.add(publicKey);
        panel.add(new JLabel("Secret message:"));
        panel.add(createTextArea(aliceMessage, true));

        panel.add(sendButton);

        panel.add(new JLabel("Encrypted message:"));
        panel.add(createTextArea(aliceEncrypted, false));

        sendButton.addActionListener(e -> sendMessage());

        return panel;
    }

    private JPanel createEvaPanel() {
        JPanel panel = createPanel("Eva - Eavesdropper");

        panel.add(new JLabel("Intercepted message:"));
        panel.add(createTextArea(evaMessage, false));

        JLabel warning = new JLabel("Private key unavailable");
        warning.setForeground(Color.RED);

        panel.add(warning);

        return panel;
    }

    private JPanel createBobPanel() {
        JPanel panel = createPanel("Bob - Receiver");

        JButton generateButton = new JButton("Generate keys");

        panel.add(generateButton);
        panel.add(new JLabel("RSA values:"));
        panel.add(createTextArea(bobKeys, false));

        panel.add(decryptButton);
        panel.add(new JLabel("Decrypted message:"));
        panel.add(createTextArea(bobMessage, false));

        generateButton.addActionListener(e -> generateKeys());
        decryptButton.addActionListener(e -> decryptMessage());

        JButton visualizeButton = new JButton("Show RSA calculations");

        visualizeButton.addActionListener(event -> {

            if (keys == null) {
                status.setText("Generate keys first.");
                return;
            }

            String message = aliceMessage.getText();

            if (message.isBlank()) {
                status.setText("Enter a message first.");
                return;
            }

            for (char character : message.toCharArray()) {
                if (character >= keys.getN()) {
                    status.setText("Message contains unsupported characters.");
                    return;
                }
            }

            new RSAVisualizer(keys, message).setVisible(true);
        });

        panel.add(visualizeButton);

        return panel;
    }

    private void generateKeys() {
        keys = RSA.generateKeys();
        encrypted = null;

        bobKeys.setText(
                "p = " + keys.getP() +
                        "\nq = " + keys.getQ() +
                        "\nn = " + keys.getN() +
                        "\nphi = " + keys.getPhi() +
                        "\ne = " + keys.getE() +
                        "\nd = " + keys.getD() +
                        "\n\nPublic key: (" + keys.getE() +
                        ", " + keys.getN() + ")" +
                        "\nPrivate key: (" + keys.getD() +
                        ", " + keys.getN() + ")"
        );

        publicKey.setText(
                "Public key: (" + keys.getE() +
                        ", " + keys.getN() + ")"
        );

        aliceEncrypted.setText("");
        evaMessage.setText("");
        bobMessage.setText("");

        sendButton.setEnabled(true);
        decryptButton.setEnabled(false);

        status.setText("Bob has shared his public key with Alice and Eva.");
    }

    private void sendMessage() {
        String message = aliceMessage.getText();

        if (message.isBlank()) {
            status.setText("Please enter a message.");
            return;
        }

        for (char character : message.toCharArray()) {
            if (character >= keys.getN()) {
                status.setText("Message contains unsupported characters.");
                return;
            }
        }

        encrypted = RSA.encryptMessage(
                message,
                keys.getE(),
                keys.getN()
        );

        String ciphertext = Arrays.toString(encrypted);

        aliceEncrypted.setText(ciphertext);
        evaMessage.setText(ciphertext);
        bobMessage.setText("");

        decryptButton.setEnabled(true);

        status.setText("Alice sent the message. Eva intercepted it. Bob received it.");
    }

    private void decryptMessage() {
        bobMessage.setText(
                RSA.decryptMessage(
                        encrypted,
                        keys.getD(),
                        keys.getN()
                )
        );

        status.setText("Bob decrypted the message using his private key.");
    }

    private JPanel createPanel(String title) {
        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                new EmptyBorder(10, 10, 10, 10)
        ));

        return panel;
    }

    private JScrollPane createTextArea(JTextArea area, boolean editable) {
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        return new JScrollPane(area);
    }
}
