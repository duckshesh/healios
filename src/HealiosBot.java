import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HealiosBot extends JFrame {

    private JPanel chatPanel;
    private JTextField inputField;
    private JButton sendButton;
    private Connection conn;

    private int state = 0;
    private String name, ageGroup, gender, symptoms;

    static class Disease {
        String name;
        List<String> symptoms;
        String treatment;

        Disease(String name, List<String> symptoms, String treatment) {
            this.name = name;
            this.symptoms = symptoms;
            this.treatment = treatment;
        }
    }

    private List<Disease> diseases = new ArrayList<>();

    public HealiosBot() {
        // 🌸 Main window
        setTitle("🩹 Healios - First Aid Assistant");
        setSize(750, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(255, 240, 245));
        setLayout(new BorderLayout());

        // --- Tabs ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(new Color(255, 105, 180));

        // --- Healios Chat Tab ---
        JPanel chatTab = new JPanel(new BorderLayout());
        chatTab.setBackground(new Color(255, 240, 245));

        // Header
        JLabel header = new JLabel("Healios - Your Health Helper", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(255, 182, 193));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setBorder(new EmptyBorder(15, 0, 15, 0));
        chatTab.add(header, BorderLayout.NORTH);

        // Chat area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(255, 240, 245));
        chatPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JScrollPane scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 182, 193), 2));
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        chatTab.add(scrollPane, BorderLayout.CENTER);

        // Input area
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        inputPanel.setBackground(new Color(255, 240, 245));

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        inputField.setBorder(BorderFactory.createLineBorder(new Color(255, 182, 193), 2));

        sendButton = new JButton("Send<3");
        sendButton.setBackground(new Color(255, 105, 180));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        sendButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatTab.add(inputPanel, BorderLayout.SOUTH);

        // --- WHO / Red Cross Info Tab ---
        JPanel infoTab = new JPanel(new BorderLayout());
        infoTab.setBackground(Color.WHITE);

        JLabel infoHeader = new JLabel(" WHO & Red Cross Resources", SwingConstants.CENTER);
        infoHeader.setOpaque(true);
        infoHeader.setBackground(new Color(255, 182, 193));
        infoHeader.setForeground(Color.WHITE);
        infoHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        infoHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        infoTab.add(infoHeader, BorderLayout.NORTH);

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setText("""
                ~ Health Resources from WHO & Red Cross ~

                <3 World Health Organization (WHO)
                - Provides up-to-date global health information.
                - Visit: https://www.who.int
                - First-aid guides for fever, dehydration, and injuries.

                + International Red Cross
                - Offers first-aid training and emergency response.
                - Visit: https://www.ifrc.org
                - Learn CPR, bleeding control, and basic rescue.

                ⚠️ Healios provides educational first-aid information only.
                Always consult a professional for diagnosis or treatment.
                """);
        infoArea.setBackground(new Color(255, 250, 250));
        infoArea.setBorder(new EmptyBorder(15, 20, 15, 20));

        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setBorder(BorderFactory.createEmptyBorder());
        infoTab.add(infoScroll, BorderLayout.CENTER);

        // --- Add tabs ---
        tabs.addTab("💬 Healios Chat", chatTab);
        tabs.addTab("📚 Resources", infoTab);
        add(tabs, BorderLayout.CENTER);

        // --- Events ---
        sendButton.addActionListener(e -> handleUserInput());
        inputField.addActionListener(e -> handleUserInput());

        // --- Database + greeting ---
        connectToDatabase();
        createTableIfNotExists();
        loadDiseases();
        botReply("Hi there! I'm Healios, your friendly first-aid bot. What's your name?");
    }

    // --- Database setup ---
    private void connectToDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:healthbot.db");
            conn.setAutoCommit(true);
            System.out.println("✅ SQLite connected");
        } catch (Exception e) {
            botReply("⚠️ Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTableIfNotExists() {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS diseases (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT,
                    symptoms TEXT,
                    treatment TEXT)
                    """);

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM diseases");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("""
                        INSERT INTO diseases (name, symptoms, treatment) VALUES
                        ('Dengue', 'fever,rash,joint pain', 'Stay hydrated and consult a doctor.'),
                        ('Malaria', 'fever,chills,vomiting', 'Take prescribed antimalarial medication.'),
                        ('Flu', 'fever,cough,fatigue', 'Rest, drink fluids, and take OTC meds.'),
                        ('Common Cold', 'fever,cough,sneezing,body pain', 'Rest, take paracetamol, and see a doctor if severe.')
                        
                        """);
                System.out.println("🌱 Sample data inserted");
            }
            rs.close();
        } catch (SQLException e) {
            botReply("⚠️ Database error: " + e.getMessage());
        }
    }

    private void loadDiseases() {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM diseases");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                String[] symArr = rs.getString("symptoms").split(",");
                String treatment = rs.getString("treatment");
                diseases.add(new Disease(name, Arrays.asList(symArr), treatment));
            }
            rs.close();
            ps.close();
            System.out.println("✅ Diseases loaded: " + diseases.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addBubble(String message, boolean fromBot) {
        JPanel bubble = new JPanel(new BorderLayout());
        bubble.setBackground(fromBot ? new Color(245, 212, 240) : new Color(220, 240, 255));
        bubble.setBorder(BorderFactory.createLineBorder(new Color(255, 182, 193), 1));
        bubble.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        JLabel text = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        text.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        text.setBorder(new EmptyBorder(10, 14, 10, 14));
        bubble.add(text, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(255, 240, 245));
        if (fromBot) wrapper.add(bubble, BorderLayout.WEST);
        else wrapper.add(bubble, BorderLayout.EAST);

        chatPanel.add(wrapper);
        chatPanel.add(Box.createVerticalStrut(8));
        chatPanel.revalidate();
        chatPanel.repaint();

        JScrollBar vertical = ((JScrollPane) chatPanel.getParent().getParent()).getVerticalScrollBar();
        SwingUtilities.invokeLater(() -> vertical.setValue(vertical.getMaximum()));
    }

    private void botReply(String message) { addBubble("🤖 " + message, true); }
    private void userReply(String message) { addBubble("🧍 " + message, false); }

    private void handleUserInput() {
        String userText = inputField.getText().trim();
        if (userText.isEmpty()) return;
        userReply(userText);
        inputField.setText("");

        switch (state) {
            case 0 -> { name = userText; state++; botReply("Nice to meet you, " + name + "! What's your age group?"); }
            case 1 -> { ageGroup = userText; state++; botReply("Thanks! What's your gender?"); }
            case 2 -> { gender = userText; state++; botReply("Perfect. Now tell me your main symptom 🩺"); }
            case 3 -> {
                symptoms = userText.toLowerCase();
                state++;
                botReply("Analyzing your symptoms...");
                new Thread(() -> {
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                    List<Disease> matches = new ArrayList<>();
                    for (Disease d : diseases)
                        for (String s : d.symptoms)
                            if (symptoms.contains(s.trim())) { matches.add(d); break; }
                    if (matches.isEmpty()) botReply("Hmm... I couldn’t find anything specific. Please consult a doctor.");
                    else {
                        StringBuilder res = new StringBuilder("Based on your symptom, you might want to check these out:<br>");
                        for (Disease d : matches) res.append("=> ").append(d.name).append("<br>");
                        res.append("Type one to learn about the treatment.");
                        botReply(res.toString());
                    }
                }).start();
            }
            case 4 -> {
                String choice = userText.toLowerCase();
                Disease selected = diseases.stream().filter(d -> d.name.toLowerCase().equals(choice)).findFirst().orElse(null);
                if (selected != null) botReply("Treatment for " + selected.name + ": " + selected.treatment);
                else botReply("Sorry, I didn’t recognize that. Try typing the disease name exactly.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HealiosBot().setVisible(true));
    }
}



