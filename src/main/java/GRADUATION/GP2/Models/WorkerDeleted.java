package GRADUATION.GP2.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "worker_deleted")
public class WorkerDeleted {
    @Id
    private String nationalityNumber;

    public WorkerDeleted(String nationalityNumber) {
        this.nationalityNumber=nationalityNumber;
    }

    public WorkerDeleted() {

    }
    public String getNationalityNumber() {
        return nationalityNumber;
    }

    public void setNationalityNumber(String nationalityNumber) {
        this.nationalityNumber = nationalityNumber;
    }
}
