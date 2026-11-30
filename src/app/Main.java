public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to the voting system that people trust");

        Election election = new Election("Student Government");
        Admin admin = new Admin("11111111", "admin.user@ashesi.edu.gh", "admin123", "Ada Admin");

        if (election.getCandidates().size() == 0) {
            admin.addCandidate(election, "22222222", "ada.cand@ashesi.edu.gh", "cand1234", "Ada", "President", "I care");
            Voter voter = new Voter("33333333", "kofi.voter@ashesi.edu.gh", "Kofi", "voter123", "student");
            admin.registerVoter(voter);
            admin.openElection(election);

            Ballot ballot = new Ballot();
            ballot.choose("President", "Ada");
            voter.castVote(election, ballot);
            admin.closeElection(election);
        }

        System.out.println("Election: " + election.getTitle());
        election.getResults();
    }
}
