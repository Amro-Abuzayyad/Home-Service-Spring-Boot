package GRADUATION.GP2.Models;

public class CustomerWorkerAdminLoginDto {
    private String userName;
    private String password;
    private String fullName;
     public CustomerWorkerAdminLoginDto(String userName, String password, String fullName){
         this.userName=userName;
         this.password=password;
         this.fullName=fullName;
     }
    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }
}
