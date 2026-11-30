public class Voter extends User {
    private String userType;

    public Voter(String userID, String email, String name, String password, String userType) {
        super(userID, email, password, name);
        this.userType = userType;
    }

    public void castVote(Election election, Ballot ballot) {
        if (!canVote()) {
            System.out.println("You cannot vote");
            return;
        }
        if (election == null) {
            System.out.println("No election");
            return;
        }
        if (ballot == null || !ballot.isComplete()) {
            System.out.println("Ballot is not complete");
            return;
        }
        election.submitBallot(this, ballot);
    }

    @Override
    public boolean canVote() {
        return true;
    }

    @Override
    public void whoAreYou() {
        System.out.println("I am a voter");
    }
}