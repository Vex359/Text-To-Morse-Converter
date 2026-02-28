import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.net.Socket;
import java.io.PrintWriter;
import java.util.HashMap;

public class MorseSender extends JFrame {

    private JTextField inputField;
    private JTextArea morseArea;

    // Replace with your ESP8266 IP
    private static final String ESP_IP = "192.168.137.29";
    private static final int PORT = 8080;

    private HashMap<Character, String> morseMap = new HashMap<>();

    public MorseSender() {

        setTitle("WiFi Morse Code Sender");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel titleLabel = new JLabel("Morse Code WiFi Sender", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(33, 97, 140));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(33, 97, 140), 2),
                " Type Text & Press ENTER ",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                new Color(33, 97, 140)
        ));

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        inputField.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        inputPanel.add(inputField, BorderLayout.CENTER);

        morseArea = new JTextArea();
        morseArea.setEditable(false);
        morseArea.setFont(new Font("Consolas", Font.BOLD, 18));
        morseArea.setLineWrap(true);
        morseArea.setWrapStyleWord(true);
        morseArea.setBackground(new Color(20, 20, 20));
        morseArea.setForeground(new Color(0, 255, 120));
        morseArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(morseArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(33, 97, 140), 2),
                " Morse Code Preview ",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                new Color(33, 97, 140)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(new Color(240, 244, 248));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        initializeMorseMap();

        // ENTER key sends text
        inputField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendText();
            }
        });
    }

    private void initializeMorseMap() {
        morseMap.put('A', ".-");
        morseMap.put('B', "-...");
        morseMap.put('C', "-.-.");
        morseMap.put('D', "-..");
        morseMap.put('E', ".");
        morseMap.put('F', "..-.");
        morseMap.put('G', "--.");
        morseMap.put('H', "....");
        morseMap.put('I', "..");
        morseMap.put('J', ".---");
        morseMap.put('K', "-.-");
        morseMap.put('L', ".-..");
        morseMap.put('M', "--");
        morseMap.put('N', "-.");
        morseMap.put('O', "---");
        morseMap.put('P', ".--.");
        morseMap.put('Q', "--.-");
        morseMap.put('R', ".-.");
        morseMap.put('S', "...");
        morseMap.put('T', "-");
        morseMap.put('U', "..-");
        morseMap.put('V', "...-");
        morseMap.put('W', ".--");
        morseMap.put('X', "-..-");
        morseMap.put('Y', "-.--");
        morseMap.put('Z', "--..");
        morseMap.put(' ', " ");
    }

    private void sendText() {
        try {
            String text = inputField.getText().toUpperCase().trim();

            if (text.isEmpty()) return;

            // Show Morse preview locally
            StringBuilder morse = new StringBuilder();
            for (char c : text.toCharArray()) {
                if (morseMap.containsKey(c)) {
                    morse.append(morseMap.get(c)).append(" ");
                }
            }
            morseArea.setText(morse.toString().trim());

            // Send NORMAL TEXT to ESP
            Socket socket = new Socket(ESP_IP, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            out.println(text);   // send plain text
            socket.close();

            inputField.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Connection Error:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MorseSender().setVisible(true);
            }
        });
    }
}