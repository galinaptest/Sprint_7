package requests.body;

public class CourierCreateWithoutPassword {
    private String login;
    private String firstName;

    public CourierCreateWithoutPassword(String login, String firstName)
    {
        this.login=login;
        this.firstName=firstName;
    }
    public CourierCreateWithoutPassword(){}

    public String getLogin() {
        return login;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setLogin(String login) {
        this.login = login;
    }

     public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}
