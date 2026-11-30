import java.util.ArrayList;
import db.Db;

public class Admin extends User {
    private ArrayList<Voter> voters;

    public Admin(String userID, String email, String password, String name) {
        super(userID, email, password, name);
        this.voters = new ArrayList<>();
        loadVoters();
    }

    public void addCandidate(Election election, String userID, String email, String password, String name, String position, String biography) {
        if (election == null) {
            System.out.println("No election");
            return;
        }
        if (Db.userIdExists(userID)) {
            System.out.println("This id is already used");
            return;
        }
        try {
            Candidate candidate = new Candidate(userID, email, password, name, position, biography);
            if (!Db.addCandidate(userID, email, password, name, position, biography)) {
                return;
            }
            election.getCandidates().add(candidate);
            System.out.println("Candidate added: " + name);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add candidate: " + e.getMessage());
        }
    }

    public void registerVoter(Voter voter) {
        if (voter == null) {
            System.out.println("No voter to register");
            return;
        }
        if (Db.userIdExists(voter.getUserID())) {
            System.out.println("Voter already registered");
            return;
        }
        if (!Db.addUser(voter.getUserID(), voter.getEmail(), voter.getPassword(), voter.getName(), "voter")) {
            return;
        }
        voters.add(voter);
        System.out.println("Voter registered: " + voter.getName());
    }

    public void openElection(Election election) {
        if (election == null) {
            System.out.println("No election");
            return;
        }
        if (!Db.saveElection(election.getTitle(), true)) {
            return;
        }
        election.setOpen(true);
        System.out.println(election.getTitle() + " is open");
    }

    public void closeElection(Election election) {
        if (election == null) {
            System.out.println("No election");
            return;
        }
        if (!Db.saveElection(election.getTitle(), false)) {
            return;
        }
        election.setOpen(false);
        System.out.println(election.getTitle() + " is closed");
    }

    private void loadVoters() {
        ArrayList<String> rows = Db.getUsers();
        for (int i = 0; i < rows.size(); i++) {
            String[] parts = rows.get(i).split(",");
            if (parts.length < 5 || !parts[4].equals("voter")) {
                continue;
            }
            try {
                voters.add(new Voter(parts[0], parts[1], parts[3], parts[2], "student"));
            } catch (IllegalArgumentException e) {
                System.out.println("Skipped a bad voter row");
            }
        }
    }

    public ArrayList<Voter> getVoters() {
        return voters;
    }

    @Override
    public boolean canVote() {
        return false;
    }

    @Override
    public void whoAreYou() {
        System.out.println("I am an admin");
    }
}
