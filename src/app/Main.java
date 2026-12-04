
import db.Db;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        if (needsTypingFix(args)) {
            restartSoYouCanType();
            return;
        }

        Scanner in = new Scanner(System.in);
        Election election = new Election("Student Government");

        System.out.println("Welcome to the voting system");
        System.out.println("Sign in with your email and password.");

        while (true) {
            System.out.println();
            System.out.println("Enter your email:");
            String email = in.nextLine().trim();

            System.out.println("Enter your password:");
            String password = in.nextLine().trim();

            String[] user = findUser(email, password);

            if (user == null) {
                System.out.println("Wrong email or password");
                continue;
            }

            if (user[4].equals("admin")) {
                Admin admin = new Admin(
                    user[0], user[1], user[2], user[3]
                );
                adminMenu(in, admin, election);

            } else {
                Voter voter = new Voter(
                    user[0], user[1], user[3], user[2], "student"
                );
                voterMenu(in, voter, election);
            }
        }
    }

    // ADMIN MENU
    private static void adminMenu(
        Scanner in, Admin admin, Election election
    ) {

        while (true) {
            System.out.println();
            System.out.println("Hello " + admin.getName());
            System.out.println("1. Voters");
            System.out.println("2. Candidates");
            System.out.println("3. Votes");
            System.out.println("4. Open election");
            System.out.println("5. Close election");
            System.out.println("6. Log out");
            System.out.println("7. Display candidate Statistics");
            System.out.println("8. Add voter");
            System.out.println("9. Add candidate");
            System.out.println("10. Set election title");
            System.out.println("Choose a number:");

            String choice = in.nextLine().trim();

            if (choice.equals("1")) {
                printVoters();

            } else if (choice.equals("2")) {
                printCandidates(election);

            } else if (choice.equals("3")) {
                printVotes(election);

            } else if (choice.equals("4")) {
                admin.openElection(election);

            } else if (choice.equals("5")) {
                admin.closeElection(election);

            } else if (choice.equals("6")) {
                return;
            } else if (choice.equals("7")){
                int votes = Db.countVotes("Ada","President");
                System.out.println(votes);

            }
             else if (choice.equals("8")) {
                addVoter(in, admin);

            } else if (choice.equals("9")) {
                addCandidate(in, admin, election);

            } else if (choice.equals("10")) {
                setElectionTitle(in, election);

            } else {
                System.out.println("Pick a number from the list");
            }
        }
    }

    // VOTER MENU
    private static void voterMenu(
        Scanner in, Voter voter, Election election
    ) {

        while (true) {
            System.out.println();
            System.out.println("Hello " + voter.getName());

            if (election.isOpen()) {
                System.out.println("Election is open");
            } else {
                System.out.println("Election is closed");
            }

            System.out.println("1. See candidates");
            System.out.println("2. Vote");
            System.out.println("3. My vote");
            System.out.println("4. Log out");
            System.out.println("Choose a number:");

            String choice = in.nextLine().trim();

            if (choice.equals("1")) {
                printCandidates(election);

            } else if (choice.equals("2")) {
                castVote(in, voter, election);

            } else if (choice.equals("3")) {
                printMyVote(voter);

            } else if (choice.equals("4")) {
                return;

            } else {
                System.out.println("Pick a number from the list");
            }
        }
    }

    // CAST VOTE
    private static void castVote(
        Scanner in, Voter voter, Election election
    ) {

        if (!election.isOpen()) {
            System.out.println("The election is closed");
            return;
        }

        if (Db.hasVoted(voter.getUserID())) {
            System.out.println("You already voted");
            return;
        }

        ArrayList<Candidate> candidates = election.getCandidates();

        if (candidates.size() == 0) {
            System.out.println("No candidates yet");
            return;
        }

        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);

            System.out.println(
                (i + 1) + ". " + candidate.getName()
                + " - " + candidate.getPosition()
            );
        }

        System.out.println("Enter the candidate number:");
        String text = in.nextLine().trim();

        int number = 0;

        try {
            number = Integer.parseInt(text);

        } catch (NumberFormatException e) {
            System.out.println("Type a number");
            return;
        }

        if (number < 1 || number > candidates.size()) {
            System.out.println("That number is not on the list");
            return;
        }

        Candidate chosen = candidates.get(number - 1);

        Ballot ballot = new Ballot();
        ballot.choose(chosen.getPosition(), chosen.getName());

        voter.castVote(election, ballot);
    }

    // DISPLAY VOTERS
    private static void printVoters() {

        ArrayList<String> rows = Db.getUsers();

        for (int i = 0; i < rows.size(); i++) {
            String[] parts = rows.get(i).split(",");

            if (parts.length < 5 || !parts[4].equals("voter")) {
                continue;
            }

            System.out.println(parts[3] + " - " + parts[1]);
        }
    }

    // DISPLAY CANDIDATES
    private static void printCandidates(Election election) {

        ArrayList<Candidate> candidates = election.getCandidates();

        for (int i = 0; i < candidates.size(); i++) {
            Candidate candidate = candidates.get(i);

            System.out.println(
                candidate.getName() + " - " + candidate.getPosition()
            );
        }
    }

    // DISPLAY VOTE COUNTS
    private static void printVotes(Election election) {

        ArrayList<Candidate> candidates = election.getCandidates();
        ArrayList<String> votes = Db.getVotes();

        for (int i = 0; i < candidates.size(); i++) {

            String name = candidates.get(i).getName();
            int count = 0;

            for (int j = 0; j < votes.size(); j++) {
                String[] parts = votes.get(j).split(",");

                if (parts.length >= 3 && parts[2].equals(name)) {
                    count = count + 1;
                }
            }

            System.out.println(name + " - " + count);
        }
    }

    // DISPLAY MY VOTE
    private static void printMyVote(Voter voter) {

        ArrayList<String> votes = Db.getVotes();

        for (int i = 0; i < votes.size(); i++) {
            String[] parts = votes.get(i).split(",");

            if (parts.length >= 3 && parts[0].equals(voter.getUserID())) {
                System.out.println(
                    "You voted for " + parts[2] + " (" + parts[1] + ")"
                );
                return;
            }
        }

        System.out.println("You have not voted");
    }

    // ADD VOTER
    private static void addVoter(Scanner in, Admin admin) {

        System.out.println("\n--- Register New Voter ---");

        System.out.println("Enter voter ID (exactly 8 characters):");
        String userID = in.nextLine().trim();

        System.out.println(
            "Enter voter email (e.g. student@ashesi.edu.gh):"
        );
        String email = in.nextLine().trim();

        System.out.println("Enter voter name:");
        String name = in.nextLine().trim();

        System.out.println("Enter voter password (exactly 8 characters):");
        String password = in.nextLine().trim();

        // Validate voter ID
        if (userID.length() != 8) {
            System.out.println(
                "Invalid ID. ID must be exactly 8 characters."
            );
            return;
        }

        // Validate email
        if (!email.endsWith("@ashesi.edu.gh")) {
            System.out.println(
                "Invalid email. Use your Ashesi email."
            );
            return;
        }

        // Validate password
        if (password.length() != 8) {
            System.out.println(
                "Invalid password. Password must be exactly 8 characters."
            );
            return;
        }

        // Validate name
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        try {
            Voter voter = new Voter(
                userID, email, name, password, "student"
            );

            admin.registerVoter(voter);

        } catch (IllegalArgumentException e) {
            System.out.println(
                "Could not register voter: " + e.getMessage()
            );
        }
    }

    // ADD CANDIDATE
    private static void addCandidate(
        Scanner in, Admin admin, Election election
    ) {

        System.out.println("\n--- Register New Candidate ---");

        System.out.println("Enter candidate ID (exactly 8 characters):");
        String userID = in.nextLine().trim();

        System.out.println("Enter candidate email (e.g. student@ashesi.edu.gh):");
        String email = in.nextLine().trim();

        System.out.println("Enter candidate name:");
        String name = in.nextLine().trim();

        System.out.println("Enter candidate password (exactly 8 characters):");
        String password = in.nextLine().trim();

        System.out.println("Enter candidate position:");
        String position = in.nextLine().trim();

        System.out.println("Enter candidate biography:");
        String biography = in.nextLine().trim();

        if (userID.length() != 8) {
            System.out.println("Invalid ID. ID must be exactly 8 characters.");
            return;
        }

        if (!email.endsWith("@ashesi.edu.gh")) {
            System.out.println("Invalid email. Use an Ashesi email.");
            return;
        }

        if (password.length() != 8) {
            System.out.println("Invalid password. Password must be exactly 8 characters.");
            return;
        }

        if (name.isEmpty() || position.isEmpty() || biography.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        admin.addCandidate(
            election,
            userID,
            email,
            password,
            name,
            position,
            biography
        );
    }

    // SET ELECTION TITLE
    private static void setElectionTitle(
        Scanner in, Election election
    ) {

        System.out.println("\n--- Set Election Title ---");
        System.out.println("Current title: " + election.getTitle());

        System.out.println("Enter new election title:");
        String title = in.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Election title cannot be empty.");
            return;
        }

        if (Db.saveElection(title, election.isOpen())) {
            election.setTitle(title);
            System.out.println("Election title updated successfully.");
        }
    }

    // CHECK TERMINAL INPUT
    private static boolean needsTypingFix(String[] args) {

        if (System.getenv("MSYSTEM") == null) {
            return false;
        }

        if (System.console() != null) {
            return false;
        }

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--typed")) {
                return false;
            }
        }

        return true;
    }

    // RESTART TERMINAL
    private static void restartSoYouCanType() {

        try {
            String classpath = System.getProperty("java.class.path");

            ProcessBuilder builder = new ProcessBuilder(
                "winpty", "java", "-cp", classpath, "Main", "--typed"
            );

            builder.inheritIO();

            Process process = builder.start();
            System.exit(process.waitFor());

        } catch (Exception e) {
            System.out.println("Could not read the keyboard.");
            System.out.println("Run this command instead: winpty java Main");
        }
    }

    // FIND USER
    private static String[] findUser(String email, String password) {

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

}

