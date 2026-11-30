public class Ballot {
    private String position;
    private String candidateName;

    public Ballot() {
        this.position = "";
        this.candidateName = "";
    }

    public void choose(String position, String name) {
    }

    public boolean isComplete() {
        return false;
    }

    public String getPosition() {
        return position;
    }

    public String getCandidateName() {
        return candidateName;
    }
}
