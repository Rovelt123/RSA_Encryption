
package app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RSAVisualizer extends JFrame {

    private final List<String> titles = new ArrayList<>();
    private final List<String> steps = new ArrayList<>();

    private int currentStep = 0;

    private final JLabel title = new JLabel();
    private final JLabel progress = new JLabel();
    private final JTextArea content = new JTextArea();

    private final JButton previous = new JButton("Previous");
    private final JButton next = new JButton("Next step");

    public RSAVisualizer(RSAKeys keys, String message) {

        setTitle("RSA - Step by step");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createSteps(keys, message);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        content.setEditable(false);
        content.setFont(new Font("Monospaced", Font.PLAIN, 16));
        content.setBackground(new Color(17, 24, 39));
        content.setForeground(new Color(134, 239, 172));
        content.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel navigation = new JPanel(new BorderLayout());

        navigation.add(previous, BorderLayout.WEST);
        navigation.add(progress, BorderLayout.CENTER);
        navigation.add(next, BorderLayout.EAST);

        progress.setHorizontalAlignment(SwingConstants.CENTER);

        previous.addActionListener(event -> {
            currentStep--;
            showStep();
        });

        next.addActionListener(event -> {
            currentStep++;
            showStep();
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(content), BorderLayout.CENTER);
        panel.add(navigation, BorderLayout.SOUTH);

        add(panel);

        showStep();
    }

    private void addStep(String title, String content) {
        titles.add(title);
        steps.add(content);
    }

    private void showStep() {

        title.setText(titles.get(currentStep));
        content.setText(steps.get(currentStep));
        content.setCaretPosition(0);

        progress.setText(
                "Step " + (currentStep + 1) + " / " + steps.size()
        );

        previous.setEnabled(currentStep > 0);
        next.setEnabled(currentStep < steps.size() - 1);
    }

    private void createSteps(RSAKeys keys, String message) {

        int p = keys.getP();
        int q = keys.getQ();
        int n = keys.getN();
        int phi = keys.getPhi();
        int e = keys.getE();
        int d = keys.getD();

        // STEP 1 - Prime numbers

        addStep("1. Prime numbers",
                "p = " + p +
                        "\nq = " + q +
                        "\n\nTwo different prime numbers.");

        // STEP 2 - Modulus

        addStep("2. Calculate n",
                "n = p * q" +
                        "\nn = " + p + " * " + q +
                        "\nn = " + n);

        // STEP 3 - Euler's totient

        addStep("3. Euler's totient",
                "phi = (p - 1) * (q - 1)" +
                        "\nphi = " + (p - 1) + " * " + (q - 1) +
                        "\nphi = " + phi);

        // STEP 4 - Public exponent

        StringBuilder gcdSteps = new StringBuilder();

        gcdSteps.append("Requirement: gcd(e, phi) = 1\n\n");

        for (int candidate = 2; candidate <= e; candidate++) {

            int result = RSA.gcd(candidate, phi);

            gcdSteps.append("gcd(")
                    .append(candidate)
                    .append(", ")
                    .append(phi)
                    .append(") = ")
                    .append(result)
                    .append("\n");
        }

        gcdSteps.append("\nEuclidean algorithm for e = ")
                .append(e)
                .append(":\n\n");

        gcdSteps.append(traceGcd(e, phi));
        gcdSteps.append("\nTime complexity: O(log(min(a, b)))");
        gcdSteps.append("\nSpace complexity: O(1)");

        addStep("4. Find e - Euclidean algorithm",
                gcdSteps.toString());

        // STEP 5 - Private exponent

        addStep("5. Find d - Modular inverse",
                "Requirement: (e * d) % phi = 1\n\n" +
                        "Start with d = 1\n" +
                        "Increment d until the requirement is met.\n\n" +
                        "(" + e + " * " + d + ") % " + phi + "\n" +
                        ((long) e * d) + " % " + phi + " = 1\n\n" +
                        "d = " + d +
                        "\n\nTime complexity: O(phi) worst case" +
                        "\nSpace complexity: O(1)");

        // STEP 6 - Keys

        addStep("6. RSA key pair",
                "Public key (e, n):\n" +
                        "(" + e + ", " + n + ")\n\n" +
                        "Private key (d, n):\n" +
                        "(" + d + ", " + n + ")\n\n" +
                        "Alice and Eva receive the public key.\n" +
                        "Bob keeps the private key.");

        // STEP 7 - Characters to numbers

        StringBuilder characters = new StringBuilder();

        characters.append("Original message: ")
                .append(message)
                .append("\n\n");

        for (char character : message.toCharArray()) {
            characters.append(character)
                    .append(" -> ")
                    .append((int) character)
                    .append("\n");
        }

        addStep("7. Convert message to numbers",
                characters.toString());

        int[] encrypted = RSA.encryptMessage(message, e, n);

        // STEP 8 - Encryption

        int m = message.charAt(0);

        addStep("8. Encryption - Square and Multiply",
                "Demonstration using the first character:\n\n" +
                        "'" + message.charAt(0) + "' = " + m +
                        "\n\nc = m^e mod n\n" +
                        "c = " + m + "^" + e + " mod " + n +
                        "\n\n" + traceModPow(m, e, n) +
                        "\nEncrypted message:\n" +
                        Arrays.toString(encrypted));

        // STEP 9 - Eva

        addStep("9. Eva intercepts the message",
                "ALICE ---------> BOB\n" +
                        "         |\n" +
                        "         v\n" +
                        "        EVA\n\n" +
                        "Intercepted message:\n" +
                        Arrays.toString(encrypted) +
                        "\n\nPublic key: (" + e + ", " + n + ")" +
                        "\nPrivate key: unavailable");

        // STEP 10 - Decryption

        int c = encrypted[0];

        String decrypted = RSA.decryptMessage(encrypted, d, n);

        addStep("10. Decryption - Square and Multiply",
                "Demonstration using the first character:\n\n" +
                        "m = c^d mod n\n" +
                        "m = " + c + "^" + d + " mod " + n +
                        "\n\n" + traceModPow(c, d, n) +
                        "\nDecrypted message:\n" + decrypted);
    }

    private String traceGcd(int a, int b) {

        StringBuilder trace = new StringBuilder();

        while (b != 0) {

            int rest = a % b;

            trace.append(a)
                    .append(" % ")
                    .append(b)
                    .append(" = ")
                    .append(rest)
                    .append("\n");

            a = b;
            b = rest;
        }

        trace.append("\ngcd = ").append(a).append("\n");

        return trace.toString();
    }

    private String traceModPow(int base, int exponent, int modulus) {

        StringBuilder trace = new StringBuilder();

        int result = 1;
        int iteration = 1;

        while (exponent > 0) {

            trace.append("Iteration ")
                    .append(iteration++)
                    .append("\n");

            trace.append("Exponent: ")
                    .append(exponent)
                    .append("\n");

            if (exponent % 2 == 1) {

                trace.append("Multiply: (")
                        .append(result)
                        .append(" * ")
                        .append(base)
                        .append(") % ")
                        .append(modulus);

                result = (result * base) % modulus;

                trace.append(" = ")
                        .append(result)
                        .append("\n");

            } else {
                trace.append("Even exponent: Skip multiply\n");
            }

            trace.append("Square: (")
                    .append(base)
                    .append(" * ")
                    .append(base)
                    .append(") % ")
                    .append(modulus);

            base = (base * base) % modulus;

            trace.append(" = ")
                    .append(base)
                    .append("\n");

            trace.append("Halve exponent: ")
                    .append(exponent)
                    .append(" / 2");

            exponent /= 2;

            trace.append(" = ")
                    .append(exponent)
                    .append("\n\n");
        }

        trace.append("Result: ").append(result);
        trace.append("\nTime complexity: O(log(exponent))");
        trace.append("\nSpace complexity of algorithm: O(1)\n");

        return trace.toString();
    }
}
