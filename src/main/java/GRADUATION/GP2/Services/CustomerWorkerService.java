package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.AdminRepository;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.UserRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerWorkerService implements UserDetailsService {


    private  final UserRepository userRepository;

    public CustomerWorkerService(UserRepository userRepository) {

        this.userRepository=userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(username));

        return new CustomerAdminWorker(user);



    }


   /* @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByUserName(username).orElse(null);
        if (customer != null) {
            return new CustomerAdminWorker(customer);
        }

        Worker worker = workerRepository.findByUserName(username).orElse(null);
        if (worker != null) {
            return new CustomerAdminWorker(worker);
        }
        Admin admin=adminRepository.findByUserName(username).orElse(null);
        if (admin!=null){
            if (worker != null) {
                return new CustomerAdminWorker(admin);
            }
        }


        throw new UsernameNotFoundException("User not found");*/
    }


