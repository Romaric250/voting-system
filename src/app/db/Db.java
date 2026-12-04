package db;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Db {
    private static final String USER_FILE = "db/user.txt";
    private static final String CANDIDATE_FILE = "db/candidate.txt";
    private static final String ELECTION_FILE = "db/election.txt";
    private static final String VOTES_FILE = "db/castvotes.txt";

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
        try {
            FileWriter out = new FileWriter(ELECTION_FILE);
            out.write("title,open\n");
            out.write(clean(title) + "," + flag + "\n");
            out.close();
            return true;
        } catch (IOException e) {
            System.out.println("Could not save " + ELECTION_FILE);
            return false;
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
    
    public static int countVotes(String candidateName, String position){
        ArrayList<String> lines =read(VOTES_FILE);
        int count = 0;
        for(int i = 0; i< lines.size(); i++){
            String[] parts = lines.get(i).split(",");
            if (parts.length >= 3 && parts[1].trim().equalsIgnoreCase(position.trim())&& parts[2].trim().equalsIgnoreCase(candidateName.trim())){
                count++;
            }

        }
        return count;
    }

          

    private static ArrayList<String> read(String file) {
        ArrayList<String> lines = new ArrayList<>();
        File dataFile = new File(file);
        if (!dataFile.exists()) {
            return lines;
        }
        try {
            Scanner in = new Scanner(dataFile);
            boolean first = true;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (!first && !line.trim().equals("")) {
                    lines.add(line);
                }
                first = false;
            }
            in.close();
        } catch (IOException e) {
            System.out.println("Could not read " + file);
        }
        return lines;
    }

    private static boolean append(String file, String header, String line) {
        try {
            File dataFile = new File(file);
            boolean writeHeader = !dataFile.exists() || dataFile.length() == 0;
            FileWriter out = new FileWriter(dataFile, true);
            if (writeHeader) {
                out.write(header + "\n");
            }
            out.write(line + "\n");
            out.close();
            return true;
        } catch (IOException e) {
            System.out.println("Could not save " + file);
            return false;
        }
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ");
    }
}
