package GRADUATION.GP2.Models;

public class CustomerAddress {

    private String governorate;
    private String zone;
    private String streetName;
    private Integer buildingNo;
    public CustomerAddress() {
    }

    public CustomerAddress(String governorate,String zone,String streetName,Integer buildingNo) {
        this.governorate=governorate;
        this.zone=zone;
        this.streetName=streetName;
        this.buildingNo=buildingNo;
    }




    public String getGovernorate() {
        return governorate;
    }

    public String getZone() {
        return zone;
    }

    public String getStreetName() {
        return streetName;
    }

    public Integer getBuildingNo() {
        return buildingNo;
    }
}
