package GRADUATION.GP2.Models;

public class CustomerProfile {
    private String name;
    private Integer point;

    public String getName() {
        return name;
    }

    public Integer getPoint() {
        return point;
    }

    public CustomerProfile(String name, Integer point) {
        this.name = name;
        this.point = point;
    }
}
