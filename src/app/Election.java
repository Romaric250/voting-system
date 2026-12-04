import java.util.ArrayList;
import db.Db;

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
        load();
    }

    public void submitBallot(Voter voter, Ballot ballot) {
        if (!isOpen) {
            System.out.println("Election is closed");
            return;
        }
        if (voter == null || ballot == null || !ballot.isComplete()) {
            System.out.println("Ballot is not complete");
            return;
        }
        if (Db.hasVoted(voter.getUserID())) {
            System.out.println("You already voted");
            return;
        }
        if (!Db.addVote(voter.getUserID(), ballot.getPosition(), ballot.getCandidateName())) {
            return;
        }
        ballots.add(ballot);
        System.out.println("Vote saved");
    }

    public void getResults() {
        if (isOpen) {
            System.out.println("Election is still open");
            return;
        }
        ArrayList<String> votes = Db.getVotes();
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < votes.size(); i++) {
            String[] parts = votes.get(i).split(",");
            if (parts.length < 3) {
                continue;
            }
            String name = parts[2];
            boolean found = false;
            for (int j = 0; j < names.size(); j++) {
                if (names.get(j).equals(name)) {
                    found = true;
                }
            }
            if (!found) {
                names.add(name);
            }
        }
        if (names.size() == 0) {
            System.out.println("No votes yet");
            return;
        }
        for (int i = 0; i < names.size(); i++) {
            int count = 0;
            for (int j = 0; j < votes.size(); j++) {
                String[] parts = votes.get(j).split(",");
                if (parts.length >= 3 && parts[2].equals(names.get(i))) {
                    count = count + 1;
                }
            }
            System.out.println(names.get(i) + ": " + count);
        }
    }

    private void load() {
        String line = Db.getElection();
        if (!line.equals("")) {
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                this.title = parts[0];
                this.isOpen = parts[1].equals("yes");
            }
        }

        ArrayList<String> candidateRows = Db.getCandidates();
        for (int i = 0; i < candidateRows.size(); i++) {
            String[] parts = candidateRows.get(i).split(",");
            if (parts.length < 6) {
                continue;
            }
            try {
                candidates.add(new Candidate(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]));
            } catch (IllegalArgumentException e) {
                System.out.println("Skipped a bad candidate row");
            }
        }

        ArrayList<String> voteRows = Db.getVotes();
        for (int i = 0; i < voteRows.size(); i++) {
            String[] parts = voteRows.get(i).split(",");
            if (parts.length < 3) {
                continue;
            }
            Ballot ballot = new Ballot();
            ballot.choose(parts[1], parts[2]);
            ballots.add(ballot);
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
