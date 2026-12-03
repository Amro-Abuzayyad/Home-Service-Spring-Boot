package GRADUATION.GP2.Models;

public class CustomerNameAndAddressDto {
    private String fullName;
    private String governorate;
    private String streetName;
    private String zone;

    public String getFullName() {
        return fullName;
    }

    public String getGovernorate() {
        return governorate;
    }

    public String getStreetName() {
        return streetName;
    }

    public String getZone() {
        return zone;
    }

    public CustomerNameAndAddressDto(String fullName, String governorate, String streetName, String zone) {
        this.fullName = fullName;
        this.governorate = governorate;
        this.streetName = streetName;
        this.zone = zone;
    }
}
