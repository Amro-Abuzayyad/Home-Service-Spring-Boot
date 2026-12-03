package GRADUATION.GP2.Models;

public class WorkerNameAndWageAndRateDto {
    private String firstName;
    private String lastName;
    private Double wage;
    private Double averageRating;
    private String nationalityNumber;

    public WorkerNameAndWageAndRateDto(String firstName, String lastName, Double wage,Double averageRate,String nationalityNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.wage = wage;
        this.averageRating=averageRate;
        this.nationalityNumber=nationalityNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Double getWage() {
        return wage;
    }


    public Double getAverageRating() {
        return averageRating;
    }

    public String getNationalityNumber() {
        return nationalityNumber;
    }
}
