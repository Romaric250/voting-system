public class Admin extends User {

    public Admin(String userID, String email, String password, String name) {
        super(userID, email, password, name);
    }

    private void addCandidate() {
    }

    private void registerVoter(Voter voter) {
    }

    private void openElection(Election election) {
    }

    private void closeElection(Election election) {
    }

    @Override
    public boolean canVote() {
        return false;
    }

    @Override
    public void whoAreYou() {
        System.out.println("I am an admin");
    }

    @Override
    public boolean login() {
        return false;
    }
}
