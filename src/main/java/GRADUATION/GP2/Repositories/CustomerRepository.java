package GRADUATION.GP2.Repositories;

import GRADUATION.GP2.Models.Customer;
import GRADUATION.GP2.Models.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer,Integer> {
    Optional<Customer> findByUserName(String userName);
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    Optional<Customer> findByUserNameAndPhoneNumber(String userName,String phoneNumber);
}
