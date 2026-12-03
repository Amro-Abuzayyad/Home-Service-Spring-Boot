package GRADUATION.GP2.Repositories;

import GRADUATION.GP2.Models.Worker;
import GRADUATION.GP2.Models.WorkerRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkerRepository extends JpaRepository<Worker,Integer> {
    List<Worker> findByWorkerRole(WorkerRole workerRole);
    Optional<Worker> findByUserName(String userName);

    Optional<Worker> findByNationalityNumber(String nationalityNumber);
    Optional<Worker> findByUserNameAndNationalityNumber(String userName,String nationalityNumber);
    Optional<Worker> findByPublicId(String publicId);


}

