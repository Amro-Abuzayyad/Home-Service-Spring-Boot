package GRADUATION.GP2.Models;

public class LoginResponseDto {
    private int id;
    private String accessToken;
    private String refreshToken;
    private String userRole;
    private String name;

    public LoginResponseDto(int id,String accessToken, String refreshToken, String userRole,String name) {
        this.id=id;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.userRole = userRole;
        this.name=name;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }



}

