public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to the voting system that people trust");
        Election election = new Election("Student Government");
        System.out.println("Election ready: " + election.getTitle());
    }
}
