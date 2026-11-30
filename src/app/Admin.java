import java.util.ArrayList;

public class Admin extends User {
    private ArrayList<Voter> voters;

    public Admin(String userID, String email, String password, String name) {
        super(userID, email, password, name);
        this.voters = new ArrayList<>();
    }

    public void addCandidate(Election election, String userID, String email, String password, String name, String position, String biography) {
        if (election == null) {
            System.out.println("No election");
            return;
        }
        try {
            Candidate candidate = new Candidate(userID, email, password, name, position, biography);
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
        for (int i = 0; i < voters.size(); i++) {
            if (voters.get(i).getUserID().equals(voter.getUserID())) {
                System.out.println("Voter already registered");
                return;
            }
        }
        voters.add(voter);
        System.out.println("Voter registered: " + voter.getName());
    }

    public void openElection(Election election) {
        if (election == null) {
            System.out.println("No election");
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
        election.setOpen(false);
        System.out.println(election.getTitle() + " is closed");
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
