public class Ballot {
    private String position;
    private String candidateName;

    public Ballot() {
        this.position = "";
        this.candidateName = "";
    }

    public void choose(String position, String name) {
        if (position == null || position.trim().equals("") || name == null || name.trim().equals("")) {
            System.out.println("Position and name are required");
            return;
        }
        this.position = position.trim();
        this.candidateName = name.trim();
    }

    public boolean isComplete() {
        return !position.equals("") && !candidateName.equals("");
    }

    public String getPosition() {
        return position;
    }

    public String getCandidateName() {
        return candidateName;
    }
}
