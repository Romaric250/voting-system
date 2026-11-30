package db;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Db {
    private static final String USER_FILE = "db/user.csv";
    private static final String CANDIDATE_FILE = "db/candidate.csv";
    private static final String ELECTION_FILE = "db/election.csv";
    private static final String VOTES_FILE = "db/castvotes.csv";

    public static boolean addUser(String userID, String email, String password, String name, String role) {
        String line = clean(userID) + "," + clean(email) + "," + clean(password) + "," + clean(name) + "," + clean(role);
        return append(USER_FILE, "userID,email,password,name,role", line);
    }

    public static boolean addCandidate(String userID, String email, String password, String name, String position, String biography) {
        String line = clean(userID) + "," + clean(email) + "," + clean(password) + "," + clean(name) + "," + clean(position) + "," + clean(biography);
        return append(CANDIDATE_FILE, "userID,email,password,name,position,biography", line);
    }

    public static boolean addVote(String voterID, String position, String candidateName) {
        String line = clean(voterID) + "," + clean(position) + "," + clean(candidateName);
        return append(VOTES_FILE, "voterID,position,candidateName", line);
    }

    public static boolean saveElection(String title, boolean open) {
        String flag = "no";
        if (open) {
            flag = "yes";
        }
        PrintWriter out = null;
        try {
            out = new PrintWriter(new FileWriter(ELECTION_FILE));
            out.println("title,open");
            out.println(clean(title) + "," + flag);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save " + ELECTION_FILE);
            return false;
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    public static ArrayList<String> getUsers() {
        return read(USER_FILE);
    }

    public static ArrayList<String> getCandidates() {
        return read(CANDIDATE_FILE);
    }

    public static ArrayList<String> getVotes() {
        return read(VOTES_FILE);
    }

    public static String getElection() {
        ArrayList<String> lines = read(ELECTION_FILE);
        if (lines.size() == 0) {
            return "";
        }
        return lines.get(0);
    }

    public static boolean userIdExists(String userID) {
        if (idInFile(USER_FILE, userID)) {
            return true;
        }
        return idInFile(CANDIDATE_FILE, userID);
    }

    public static boolean hasVoted(String voterID) {
        return idInFile(VOTES_FILE, voterID);
    }

    private static boolean idInFile(String file, String id) {
        ArrayList<String> lines = read(file);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",");
            if (parts.length > 0 && parts[0].equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static ArrayList<String> read(String file) {
        ArrayList<String> lines = new ArrayList<>();
        BufferedReader in = null;
        try {
            in = new BufferedReader(new FileReader(file));
            String line = in.readLine();
            boolean first = true;
            while (line != null) {
                if (!first && !line.trim().equals("")) {
                    lines.add(line);
                }
                first = false;
                line = in.readLine();
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    System.out.println("Could not close " + file);
                }
            }
        }
        return lines;
    }

    private static boolean append(String file, String header, String line) {
        PrintWriter out = null;
        try {
            File dataFile = new File(file);
            boolean writeHeader = !dataFile.exists() || dataFile.length() == 0;
            out = new PrintWriter(new FileWriter(dataFile, true));
            if (writeHeader) {
                out.println(header);
            }
            out.println(line);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save " + file);
            return false;
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ");
    }
}
