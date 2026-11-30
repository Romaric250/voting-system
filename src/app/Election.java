import java.util.ArrayList;

public class Election {
    private String title;
    private ArrayList<Candidate> candidates;
    private ArrayList<Ballot> ballots;
    private boolean isOpen;

    public Election(String title) {
        this.title = title;
        this.candidates = new ArrayList<>();
        this.ballots = new ArrayList<>();
        this.isOpen = false;
    }

    public void submitBallot(Voter voter, Ballot ballot) {
    }

    public void getResults() {
    }

    public String getTitle() {
        return title;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public ArrayList<Candidate> getCandidates() {
        return candidates;
    }

    public ArrayList<Ballot> getBallots() {
        return ballots;
    }
}
