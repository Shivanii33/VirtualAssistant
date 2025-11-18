import javax.crypto.*;
import javax.crypto.spec.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.security.spec.KeySpec;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class JSecuAssist extends JFrame {
    private static final String DATA_FOLDER = "data";
    private static final String KEY_FILE = DATA_FOLDER + "/keyfile.bin";
    private static final String NOTES_FILE = DATA_FOLDER + "/notes.txt";
    private static final String STORE_FILE = DATA_FOLDER + "/securestore.txt";
    private static final SecureRandom RAND = new SecureRandom();

    private JTextArea chatArea;
    private JTextField inputField;
    private SecretKey dataKey;
    private String masterPassword;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new JSecuAssist().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public JSecuAssist() throws Exception {
        setTitle("🌸 J-SecuAssist");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        Files.createDirectories(Paths.get(DATA_FOLDER));

        // --- GUI Setup ---
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        chatArea.setBackground(new Color(250, 250, 255));
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        inputField = new JTextField();
        JButton sendBtn = new JButton("Send 💬");

        // Cute rounded button
        sendBtn.setBackground(new Color(225, 200, 255));
        sendBtn.setFocusPainted(false);
        sendBtn.setBorder(new LineBorder(new Color(180, 160, 255), 2, true));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(new EmptyBorder(5, 10, 10, 10));
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendBtn, BorderLayout.EAST);

        // --- App Launcher ---
        JPanel appPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        appPanel.setBackground(new Color(240, 240, 250));

        String[] apps = {
            "📝 Notepad", "🧮 Calculator", "🎨 Paint",
            "💻 Command Prompt", "🌐 Browser", "📁 File Explorer"
        };
        JComboBox<String> appMenu = new JComboBox<>(apps);
        JButton launchBtn = new JButton("Launch 🚀");
        launchBtn.setBackground(new Color(200, 255, 220));
        appPanel.add(new JLabel("Open App: "));
        appPanel.add(appMenu);
        appPanel.add(launchBtn);

        add(appPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Master Password Setup ---
        masterPassword = JOptionPane.showInputDialog(this, "Enter Master Password:", "Security", JOptionPane.PLAIN_MESSAGE);
        if (masterPassword == null || masterPassword.isBlank()) {
            JOptionPane.showMessageDialog(this, "Password required! Exiting.");
            System.exit(0);
        }
        dataKey = loadOrCreateKey(masterPassword.toCharArray());
        appendAssistant("✨ Hello! I'm J-SecuAssist — your secure assistant is ready!");

        // --- Actions ---
        sendBtn.addActionListener(e -> handleCommand());
        inputField.addActionListener(e -> handleCommand());
        launchBtn.addActionListener(e -> {
            String selected = (String) appMenu.getSelectedItem();
            if (selected != null) {
                String clean = selected.replaceAll(".*\\s", "").toLowerCase();
                openApp(clean);
            }
        });
    }

    private void handleCommand() {
        String input = inputField.getText().trim();
        if (input.isEmpty()) return;

        appendUser(input);
        inputField.setText("");

        try {
            String lower = input.toLowerCase();

            // --- Smart Search Detection ---
            if (lower.startsWith("what ") || lower.startsWith("who ") ||
                lower.startsWith("how ")  || lower.startsWith("where ") ||
                lower.startsWith("when ") || lower.startsWith("why ")) {
                openSearch(input);
                return;
            }

            // --- Regular Commands ---
            if (lower.equals("help")) showHelp();
            else if (lower.equals("greet"))
                appendAssistant("Hello! 🌸 I'm happy to assist you today!");
            else if (lower.equals("datetime"))
                appendAssistant("⏰ Current Date/Time: " +
                        ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME));
            else if (lower.startsWith("addnote "))
                addNote(input.substring(8));
            else if (lower.startsWith("securestore ")) {
                String[] p = input.split(" ", 3);
                if (p.length < 3) {
                    appendAssistant("Usage: securestore <label> <text>");
                    return;
                }
                storeSecure(p[1], p[2], dataKey);
                appendAssistant("🔒 Secure credential saved for label: " + p[1]);
            }
            else if (lower.startsWith("secureretrieve "))
                retrieveSecure(input.substring(15).trim(), dataKey);
            else if (lower.equals("exit"))
                System.exit(0);
            else
                appendAssistant("Hmm... I didn’t quite get that 😅. Try 'help'.");
        } catch (Exception e) {
            appendAssistant("⚠️ Error: " + e.getMessage());
        }
    }


    // --- Chat Display ---
    private void appendUser(String msg) {
        chatArea.append("\n🧑 You: " + msg + "\n");
    }

    private void appendAssistant(String msg) {
        chatArea.append("🤖 J-SecuAssist: " + msg + "\n");
    }

    // --- Helper Commands ---
    private void showHelp() {
        appendAssistant("""
📘 Commands:
  greet                     - Greet the assistant
  datetime                  - Show system date/time
  addnote <msg>             - Save a plain text note
  search <query>            - Open Google search
  securestore <label> <txt> - Encrypt & store credential
  secureretrieve <label>    - Decrypt stored credential
  exit                      - Quit
""");
    }

    private void addNote(String msg) throws IOException {
        Files.write(Paths.get(NOTES_FILE),
                (ZonedDateTime.now() + " :: " + msg + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        appendAssistant("📝 Note saved successfully!");
    }

    private void openSearch(String query) {
        try {
            Desktop.getDesktop().browse(new URI("https://www.google.com/search?q=" + query.replace(" ", "+")));
            appendAssistant("🔎 Searching for: " + query);
        } catch (Exception e) {
            appendAssistant("⚠️ Error opening browser: " + e.getMessage());
        }
    }

    private void openApp(String name) {
        try {
            String cmd = null;
            switch (name) {
                case "notepad": cmd = "notepad.exe"; break;
                case "calculator": cmd = "calc.exe"; break;
                case "paint": cmd = "mspaint.exe"; break;
                case "prompt":
                case "cmd": cmd = "cmd.exe"; break;
                case "browser":
                    Desktop.getDesktop().browse(new URI("https://www.google.com"));
                    appendAssistant("🌐 Browser opened!");
                    return;
                case "explorer": cmd = "explorer.exe"; break;
                default:
                    appendAssistant("😿 I don't recognize that app!");
                    return;
            }
            new ProcessBuilder("cmd", "/c", "start", "", cmd).start();
            appendAssistant("💫 Opened " + name + " successfully!");
        } catch (Exception e) {
            appendAssistant("⚠️ Could not open " + name + ": " + e.getMessage());
        }
    }

    // --- Encryption / Decryption ---
    private static SecretKey loadOrCreateKey(char[] masterPwd) throws Exception {
        Path kf = Paths.get(KEY_FILE);
        if (Files.exists(kf)) {
            String[] parts = new String(Files.readAllBytes(kf)).split("::");
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] encKey = Base64.getDecoder().decode(parts[2]);
            SecretKey wrapKey = deriveKey(masterPwd, salt);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, wrapKey, new GCMParameterSpec(128, iv));
            return new SecretKeySpec(c.doFinal(encKey), "AES");
        } else {
            byte[] salt = randomBytes(16);
            SecretKey dataKey = genAES();
            SecretKey wrapKey = deriveKey(masterPwd, salt);
            byte[] iv = randomBytes(12);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, wrapKey, new GCMParameterSpec(128, iv));
            byte[] enc = c.doFinal(dataKey.getEncoded());
            Files.write(kf, (b64(salt) + "::" + b64(iv) + "::" + b64(enc)).getBytes());
            return dataKey;
        }
    }

    private static SecretKey genAES() throws Exception {
        KeyGenerator g = KeyGenerator.getInstance("AES");
        g.init(256);
        return g.generateKey();
    }

    private static SecretKey deriveKey(char[] pwd, byte[] salt) throws Exception {
        KeySpec spec = new PBEKeySpec(pwd, salt, 200_000, 256);
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return new SecretKeySpec(f.generateSecret(spec).getEncoded(), "AES");
    }

    private static void storeSecure(String label, String text, SecretKey key) throws Exception {
        byte[] iv = randomBytes(12);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] enc = c.doFinal(text.getBytes(StandardCharsets.UTF_8));
        Files.write(Paths.get(STORE_FILE),
                (label + "::" + b64(iv) + "::" + b64(enc) + System.lineSeparator()).getBytes(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static void retrieveSecure(String label, SecretKey key) throws Exception {
        if (!Files.exists(Paths.get(STORE_FILE))) {
            System.out.println("No secure data found.");
            return;
        }
        List<String> lines = Files.readAllLines(Paths.get(STORE_FILE));
        for (String l : lines) {
            if (l.startsWith(label + "::")) {
                String[] p = l.split("::");
                byte[] iv = Base64.getDecoder().decode(p[1]);
                byte[] enc = Base64.getDecoder().decode(p[2]);
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
                String plain = new String(c.doFinal(enc), StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(null, "Decrypted [" + label + "]: " + plain);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Label not found.");
    }

    private static byte[] randomBytes(int n) { byte[] b = new byte[n]; RAND.nextBytes(b); return b; }
    private static String b64(byte[] b) { return Base64.getEncoder().encodeToString(b); }
}
