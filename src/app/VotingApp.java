import db.Db;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

public class VotingApp extends JFrame {
    private static final Color RED = new Color(184, 92, 78);
    private static final Color CREAM = new Color(246, 241, 232);
    private static final Color CARD = new Color(255, 252, 247);
    private static final Color NOTE = new Color(228, 216, 166);

    private Election election;
    private Voter currentVoter;
    private Admin currentAdmin;
    private String selectedName;
    private String screen;
    private String openPosition;
    private boolean phone;
    private boolean updating;

    public VotingApp() {
        election = new Election("Student Government");
        currentVoter = null;
        currentAdmin = null;
        selectedName = "";
        screen = "login";
        openPosition = "";
        phone = false;
        updating = false;

        setTitle("Ashesi Voting System");
        setSize(1000, 660);
        setMinimumSize(new Dimension(340, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent event) {
                resized();
            }
        });
        showLogin();
    }

    private boolean phoneLayout() {
        if (getWidth() < 100) {
            return false;
        }
        return getWidth() < 720;
    }

    private void resized() {
        if (updating) {
            return;
        }
        boolean nowPhone = phoneLayout();
        if (nowPhone == phone) {
            return;
        }
        phone = nowPhone;
        updating = true;
        showSavedScreen();
        updating = false;
    }

    private void showSavedScreen() {
        if (screen.equals("admin")) {
            showAdmin();
        } else if (screen.equals("home")) {
            showHome();
        } else if (screen.equals("elections")) {
            showElections();
        } else if (screen.equals("vote")) {
            showVote(openPosition);
        } else if (screen.equals("status")) {
            showStatus();
        } else if (screen.equals("help")) {
            showHelp();
        } else {
            showLogin();
        }
    }

    private void showLogin() {
        screen = "login";
        currentVoter = null;
        currentAdmin = null;
        clearScreen();

        int formWidth = 340;
        if (phoneLayout()) {
            formWidth = Math.max(260, getWidth() - 48);
            JPanel top = new JPanel(new BorderLayout());
            top.setBackground(RED);
            top.setPreferredSize(new Dimension(0, 64));
            JLabel brand = whiteLabel("ASHESI VOTING SYSTEM");
            brand.setBorder(BorderFactory.createEmptyBorder(20, 16, 16, 16));
            top.add(brand, BorderLayout.CENTER);
            add(top, BorderLayout.NORTH);
        } else {
            JPanel left = new JPanel(new BorderLayout());
            left.setBackground(RED);
            left.setPreferredSize(new Dimension(220, 0));
            JLabel brand = whiteLabel("ASHESI VOTING SYSTEM");
            brand.setBorder(BorderFactory.createEmptyBorder(28, 20, 20, 20));
            left.add(brand, BorderLayout.NORTH);
            add(left, BorderLayout.WEST);
        }

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(CREAM);

        JPanel box = new JPanel();
        box.setBackground(CARD);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 220, 205)),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        box.setPreferredSize(new Dimension(formWidth, 320));
        box.setMaximumSize(new Dimension(formWidth, 340));

        JLabel title = new JLabel("Sign in");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        email.setMaximumSize(new Dimension(formWidth - 20, 40));
        password.setMaximumSize(new Dimension(formWidth - 20, 40));

        JButton signIn = new JButton("Sign In");
        signIn.setBackground(RED);
        signIn.setForeground(Color.WHITE);
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(formWidth - 20, 44));
        signIn.addActionListener(e -> tryLogin(email.getText().trim(), new String(password.getPassword())));

        box.add(title);
        box.add(Box.createVerticalStrut(16));
        box.add(leftLabel("Email"));
        box.add(email);
        box.add(Box.createVerticalStrut(10));
        box.add(leftLabel("Password"));
        box.add(password);
        box.add(Box.createVerticalStrut(18));
        box.add(signIn);
        box.add(Box.createVerticalStrut(10));
        box.add(leftLabel("Use an Ashesi email"));

        right.add(box);
        add(right, BorderLayout.CENTER);
        refresh();
    }

    private void tryLogin(String email, String password) {
        String[] found = findUser(email, password);
        if (found == null) {
            JOptionPane.showMessageDialog(this, "Wrong email or password");
            return;
        }
        if (found[4].equals("admin")) {
            currentVoter = null;
            currentAdmin = new Admin(found[0], found[1], found[2], found[3]);
            showAdmin();
            return;
        }
        currentAdmin = null;
        currentVoter = new Voter(found[0], found[1], found[3], found[2], "student");
        showHome();
    }

    private String[] findUser(String email, String password) {
        ArrayList<String> rows = Db.getUsers();
        for (int i = 0; i < rows.size(); i++) {
            String[] parts = rows.get(i).split(",");
            if (parts.length < 5) {
                continue;
            }
            if (parts[1].equals(email) && parts[2].equals(password)) {
                return parts;
            }
        }
        return null;
    }

    private void showAdmin() {
        screen = "admin";
        JPanel page = page("Welcome " + currentAdmin.getName() + "!");
        page.add(leftLabel("Admin"));
        page.add(Box.createVerticalStrut(16));
        page.add(sizedInfo("Election", election.getTitle()));
        page.add(Box.createVerticalStrut(12));
        page.add(sizedInfo("Status", openText()));
        page.add(Box.createVerticalStrut(16));

        JButton open = new JButton("Open election");
        open.addActionListener(e -> {
            currentAdmin.openElection(election);
            showAdmin();
        });
        JButton close = new JButton("Close election");
        close.addActionListener(e -> {
            currentAdmin.closeElection(election);
            showAdmin();
        });

        int buttonCols = 2;
        int buttonHeight = 44;
        if (phoneLayout()) {
            buttonCols = 1;
            buttonHeight = 96;
        }
        JPanel buttons = new JPanel(new GridLayout(0, buttonCols, 12, 8));
        buttons.setBackground(CREAM);
        buttons.add(open);
        buttons.add(close);
        keepShort(buttons, buttonHeight);
        page.add(buttons);
        page.add(Box.createVerticalStrut(16));

        ArrayList<String> voters = voterLines();
        ArrayList<String> candidates = candidateLines();
        page.add(listCard("Voters (" + voters.size() + ")", voters));
        page.add(Box.createVerticalStrut(12));
        page.add(listCard("Candidates (" + candidates.size() + ")", candidates));
        page.add(Box.createVerticalStrut(12));
        page.add(listCard("Votes per candidate", voteLines()));
        showPage(page);
    }

    private JPanel listCard(String title, ArrayList<String> lines) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(cardBorder());

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(8));

        if (lines.size() == 0) {
            card.add(leftLabel("None yet"));
        }
        for (int i = 0; i < lines.size(); i++) {
            card.add(leftLabel(lines.get(i)));
        }

        int height = 56 + lines.size() * 22;
        if (lines.size() == 0) {
            height = 78;
        }
        keepShort(card, height);
        return card;
    }

    private ArrayList<String> voterLines() {
        ArrayList<String> lines = new ArrayList<String>();
        ArrayList<String> rows = Db.getUsers();
        for (int i = 0; i < rows.size(); i++) {
            String[] parts = rows.get(i).split(",");
            if (parts.length < 5 || !parts[4].equals("voter")) {
                continue;
            }
            lines.add(parts[3] + " - " + parts[1]);
        }
        return lines;
    }

    private ArrayList<String> candidateLines() {
        ArrayList<String> lines = new ArrayList<String>();
        ArrayList<Candidate> candidates = election.getCandidates();
        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            lines.add(candidate.getName() + " - " + candidate.getPosition());
        }
        return lines;
    }

    private ArrayList<String> voteLines() {
        ArrayList<String> lines = new ArrayList<String>();
        ArrayList<Candidate> candidates = election.getCandidates();
        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            int count = votesFor(candidate.getName());
            String word = "votes";
            if (count == 1) {
                word = "vote";
            }
            lines.add(candidate.getName() + " - " + count + " " + word);
        }
        return lines;
    }

    private int votesFor(String name) {
        int count = 0;
        ArrayList<String> votes = Db.getVotes();
        for (int i = 0; i < votes.size(); i++) {
            String[] parts = votes.get(i).split(",");
            if (parts.length >= 3 && parts[2].equals(name)) {
                count = count + 1;
            }
        }
        return count;
    }

    private void showHome() {
        screen = "home";
        JPanel page = page("Welcome " + currentVoter.getName() + "!");

        JLabel heading = new JLabel("Student Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        page.add(heading);
        page.add(Box.createVerticalStrut(8));
        page.add(leftLabel("Participate in your student elections. Make your voice count."));
        page.add(Box.createVerticalStrut(16));

        int statRows = 1;
        int statCols = 3;
        int statHeight = 100;
        if (phoneLayout()) {
            statRows = 3;
            statCols = 1;
            statHeight = 250;
        }
        JPanel stats = new JPanel(new GridLayout(statRows, statCols, 12, 12));
        stats.setBackground(CREAM);
        stats.add(infoCard("Election status", openText()));
        stats.add(infoCard("Voting status", votedText()));
        stats.add(infoCard("Available positions", "" + getPositions().size()));
        keepShort(stats, statHeight);
        page.add(stats);
        page.add(Box.createVerticalStrut(16));

        page.add(positionCards());
        page.add(Box.createVerticalStrut(16));
        page.add(instructions());
        showPage(page);
    }

    private void showElections() {
        screen = "elections";
        JPanel page = page("Ashesi Student Elections");
        page.add(leftLabel("Pick a position, then choose one candidate."));
        page.add(Box.createVerticalStrut(16));
        page.add(positionCards());
        showPage(page);
    }

    private void showVote(String position) {
        screen = "vote";
        openPosition = position;
        selectedName = "";
        JPanel page = page("Cast your votes");
        page.add(leftLabel("Select one candidate. You can only vote once."));
        page.add(Box.createVerticalStrut(12));

        JLabel positionLabel = new JLabel("Position: " + position);
        positionLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        positionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(positionLabel);

        JLabel picked = new JLabel("No candidate selected");
        picked.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(Box.createVerticalStrut(8));
        page.add(picked);
        page.add(Box.createVerticalStrut(12));

        JPanel cards = cardGrid();
        int cardCount = 0;
        ArrayList<Candidate> candidates = election.getCandidates();
        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);
            if (!candidate.getPosition().equals(position)) {
                continue;
            }
            cards.add(candidateCard(candidate, picked));
            cardCount = cardCount + 1;
        }
        keepShort(cards, gridHeight(cardCount));
        page.add(cards);
        page.add(Box.createVerticalStrut(16));

        JButton clear = new JButton("Clear Selection");
        clear.addActionListener(e -> {
            selectedName = "";
            picked.setText("No candidate selected");
        });

        JButton submit = new JButton("Submit vote");
        submit.setBackground(RED);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> submitVote(position));

        int buttonCols = 2;
        int buttonHeight = 44;
        if (phoneLayout()) {
            buttonCols = 1;
            buttonHeight = 96;
        }
        JPanel buttons = new JPanel(new GridLayout(0, buttonCols, 12, 8));
        buttons.setBackground(CREAM);
        buttons.add(clear);
        buttons.add(submit);
        keepShort(buttons, buttonHeight);
        page.add(buttons);
        showPage(page);
    }

    private void submitVote(String position) {
        if (!election.isOpen()) {
            JOptionPane.showMessageDialog(this, "The election is closed");
            return;
        }
        if (Db.hasVoted(currentVoter.getUserID())) {
            JOptionPane.showMessageDialog(this, "You already voted");
            return;
        }
        if (selectedName.equals("")) {
            JOptionPane.showMessageDialog(this, "Select a candidate first");
            return;
        }

        Ballot ballot = new Ballot();
        ballot.choose(position, selectedName);
        currentVoter.castVote(election, ballot);

        if (Db.hasVoted(currentVoter.getUserID())) {
            JOptionPane.showMessageDialog(this, "Vote saved. You cannot vote again.");
            showStatus();
            return;
        }
        JOptionPane.showMessageDialog(this, "Vote was not saved");
    }

    private void showStatus() {
        screen = "status";
        JPanel page = page("My voting status");
        page.add(sizedInfo("Name", currentVoter.getName()));
        page.add(Box.createVerticalStrut(12));
        page.add(sizedInfo("Email", currentVoter.getEmail()));
        page.add(Box.createVerticalStrut(12));
        page.add(sizedInfo("Status", votedText()));
        page.add(Box.createVerticalStrut(12));
        page.add(sizedInfo("Your vote", myVoteText()));
        showPage(page);
    }

    private JPanel sizedInfo(String title, String value) {
        JPanel card = infoCard(title, value);
        keepShort(card, 84);
        return card;
    }

    private void showHelp() {
        screen = "help";
        JPanel page = page("Help");
        page.add(instructions());
        showPage(page);
    }

    private JPanel positionCards() {
        JPanel cards = cardGrid();
        ArrayList<String> positions = getPositions();
        if (positions.size() == 0) {
            cards.add(infoCard("Positions", "None yet"));
            keepShort(cards, gridHeight(1));
            return cards;
        }
        for (int i = 0; i < positions.size(); i++) {
            String position = positions.get(i);
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(CARD);
            card.setBorder(cardBorder());

            JLabel name = new JLabel(position);
            name.setFont(new Font("SansSerif", Font.BOLD, 14));
            JButton view = new JButton("View");
            view.setAlignmentX(Component.LEFT_ALIGNMENT);
            view.addActionListener(e -> showVote(position));

            card.add(name);
            card.add(Box.createVerticalStrut(8));
            card.add(leftLabel(positionDetail(position)));
            card.add(Box.createVerticalStrut(12));
            card.add(view);
            cards.add(card);
        }
        keepShort(cards, gridHeight(positions.size()));
        return cards;
    }

    private JPanel cardGrid() {
        int columns = 3;
        if (phoneLayout()) {
            columns = 1;
        } else if (getWidth() < 1000) {
            columns = 2;
        }
        JPanel cards = new JPanel(new GridLayout(0, columns, 12, 12));
        cards.setBackground(CREAM);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cards;
    }

    private int gridHeight(int count) {
        int columns = 3;
        if (phoneLayout()) {
            columns = 1;
        } else if (getWidth() < 1000) {
            columns = 2;
        }
        int rows = 1;
        if (count > 0) {
            rows = (count + columns - 1) / columns;
        }
        return rows * 150 + (rows - 1) * 12;
    }

    private void keepShort(JPanel panel, int height) {
        int width = 860;
        if (phoneLayout()) {
            width = Math.max(260, getWidth() - 70);
        }
        panel.setPreferredSize(new Dimension(width, height));
        panel.setMaximumSize(new Dimension(width, height));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private javax.swing.border.Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 220, 205)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }

    private JPanel candidateCard(Candidate candidate, JLabel picked) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(cardBorder());

        JLabel name = new JLabel(candidate.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton vote = new JButton("Vote");
        vote.setAlignmentX(Component.LEFT_ALIGNMENT);
        vote.addActionListener(e -> {
            selectedName = candidate.getName();
            picked.setText("Selected: " + selectedName);
        });

        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(leftLabel(candidate.getBiography()));
        card.add(Box.createVerticalStrut(12));
        card.add(vote);
        return card;
    }

    private JPanel instructions() {
        JPanel note = new JPanel();
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
        note.setBackground(NOTE);
        note.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        keepShort(note, 150);

        JLabel title = new JLabel("Voting instructions");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        note.add(title);
        note.add(Box.createVerticalStrut(6));
        note.add(leftLabel("Vote for one candidate."));
        note.add(leftLabel("Review your choice before you submit."));
        note.add(leftLabel("You cannot vote again after a successful submission."));
        return note;
    }

    private void showPage(JPanel page) {
        clearScreen();
        if (phoneLayout()) {
            add(sideMenu(), BorderLayout.NORTH);
        } else {
            add(sideMenu(), BorderLayout.WEST);
        }

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(CREAM);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    private JPanel sideMenu() {
        if (currentAdmin != null) {
            JPanel menu = new JPanel();
            menu.setBackground(RED);
            if (phoneLayout()) {
                menu.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 6));
            } else {
                menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
                menu.setPreferredSize(new Dimension(210, 0));
                JLabel brand = whiteLabel("ASHESI VOTING SYSTEM");
                brand.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
                menu.add(brand);
            }
            menu.add(menuButton("Dashboard", e -> showAdmin()));
            if (!phoneLayout()) {
                menu.add(Box.createVerticalGlue());
            }
            menu.add(menuButton("Log out", e -> showLogin()));
            return menu;
        }

        if (phoneLayout()) {
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            top.setBackground(RED);
            top.add(menuButton("Dashboard", e -> showHome()));
            top.add(menuButton("Elections", e -> showElections()));
            top.add(menuButton("Status", e -> showStatus()));
            top.add(menuButton("Help", e -> showHelp()));
            top.add(menuButton("Log out", e -> showLogin()));
            return top;
        }

        JPanel side = new JPanel();
        side.setBackground(RED);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(210, 0));

        JLabel brand = whiteLabel("ASHESI VOTING SYSTEM");
        brand.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        side.add(brand);

        side.add(menuButton("Dashboard", e -> showHome()));
        side.add(menuButton("Elections", e -> showElections()));
        side.add(menuButton("My voting status", e -> showStatus()));
        side.add(menuButton("Help", e -> showHelp()));
        side.add(Box.createVerticalGlue());
        side.add(menuButton("Log out", e -> showLogin()));
        return side;
    }

    private JButton menuButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(RED);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(200, 36));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(action);
        return button;
    }

    private JPanel page(String titleText) {
        JPanel page = new JPanel();
        page.setBackground(CREAM);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(title);
        page.add(Box.createVerticalStrut(16));
        return page;
    }

    private JPanel infoCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel small = new JLabel(title);
        JLabel big = new JLabel(value);
        big.setFont(new Font("SansSerif", Font.BOLD, 20));
        card.add(small);
        card.add(Box.createVerticalStrut(8));
        card.add(big);
        return card;
    }

    private JLabel leftLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel whiteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private ArrayList<String> getPositions() {
        ArrayList<String> positions = new ArrayList<String>();
        ArrayList<Candidate> candidates = election.getCandidates();
        for (int i = 0; i < candidates.size(); i++) {
            String position = candidates.get(i).getPosition();
            boolean found = false;
            for (int j = 0; j < positions.size(); j++) {
                if (positions.get(j).equals(position)) {
                    found = true;
                }
            }
            if (!found) {
                positions.add(position);
            }
        }
        return positions;
    }

    private String positionDetail(String position) {
        ArrayList<Candidate> candidates = election.getCandidates();
        int count = 0;
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i).getPosition().equals(position)) {
                count = count + 1;
            }
        }
        return count + " candidate(s)";
    }

    private String openText() {
        if (election.isOpen()) {
            return "OPEN";
        }
        return "CLOSED";
    }

    private String votedText() {
        if (Db.hasVoted(currentVoter.getUserID())) {
            return "Voted";
        }
        return "Not yet voted";
    }

    private String myVoteText() {
        ArrayList<String> votes = Db.getVotes();
        for (int i = 0; i < votes.size(); i++) {
            String[] parts = votes.get(i).split(",");
            if (parts.length >= 3 && parts[0].equals(currentVoter.getUserID())) {
                return parts[2] + " for " + parts[1];
            }
        }
        return "No vote yet";
    }

    private void clearScreen() {
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
    }

    private void refresh() {
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        VotingApp app = new VotingApp();
        app.setVisible(true);
    }
}
