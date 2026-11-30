public abstract class User {
   final private String USER_ID;
    private String email;
    private String password;
    private String name;

    public User(String userID, String email, String password, String name) {

        if (userID == null || userID.trim().isEmpty() || userID.length() != 8) {
            throw new IllegalArgumentException("Invalid user ID: must be 8 characters");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (!verifyEmail(email) || !verifyPassord(password)) {
            throw new IllegalArgumentException("Invalid email or password");
        }


        this.USER_ID = userID;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public User() {
        this("00000000", "romaric.lonfonyuy@ashesi.edu.gh", "ashesioo", "John Doe");
    }


    public boolean verifyPassord(String password){
          if (password == null || password.trim().isEmpty() || password.length() != 8 ){
            System.err.println("Password does not have the correct format. Please try again");
            return false;
        }
        return true;
    }


    public boolean verifyEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@") || !email.contains(".")
                || !email.endsWith("@ashesi.edu.gh")) {
            System.err.println("Invalid email. Example: romaric.lonfonyuy@ashesi.edu.gh");
            return false;
        }
        return true;
    }




    public String getUserID() {
        return this.USER_ID;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        if (verifyPassord(password)) {
            this.password = password;
        }
    }

    public void setEmail(String email) {
        if (verifyEmail(email)) {
            this.email = email;
        }
    }

    public boolean login(String email, String password) {
        if (email != null && email.equals(this.email) && password != null && password.equals(this.password)) {
            System.out.println("Login successful");
            return true;
        }
        System.out.println("Wrong email or password");
        return false;
    }

    abstract public boolean canVote();
    abstract public void whoAreYou();





}
