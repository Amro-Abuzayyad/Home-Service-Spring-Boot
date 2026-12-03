package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.UserRepository;
import GRADUATION.GP2.Repositories.WorkerDeletedRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final WorkerRepository workerRepository;
    private final PasswordEncoder passwordEncoder;
    private final WorkerDeletedRepository workerDeletedRepository;
    private final JwtUtilService jwtUtilService;

    public UserService(UserRepository userRepository, CustomerRepository customerRepository, WorkerRepository workerRepository, PasswordEncoder passwordEncoder, WorkerDeletedRepository workerDeletedRepository, JwtUtilService jwtUtilService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.workerRepository = workerRepository;
        this.passwordEncoder = passwordEncoder;
        this.workerDeletedRepository = workerDeletedRepository;
        this.jwtUtilService = jwtUtilService;
    }
    public String signUpCustomer( CustomerSignUpDto customerSignUpDto){
        Customer customer=new Customer();


        Optional<Customer> existingCustomer = customerRepository.findByUserName(customerSignUpDto.getUserName());
        Optional<Customer> existingByPhoneNumber=customerRepository.findByPhoneNumber(customerSignUpDto.getPhoneNumber());
        if (existingCustomer.isPresent())
            throw new "IllegalArgumentException"("username is used please select another username");
        if(existingByPhoneNumber.isPresent())
            throw new IllegalArgumentException("phone number is used please select another phone number");
        String[] parts = customerSignUpDto.getFullName().trim().split("\\s+", 2);
        customer.setFirstName(parts[0]);
        customer.setLastName(parts.length > 1 ? parts[1] : "");
        customer.setUserName(customerSignUpDto.getUserName());
        customer.setPassword(passwordEncoder.encode(customerSignUpDto.getPassword()));
        customer.setPhoneNumber(customerSignUpDto.getPhoneNumber());
        customer.setUserRole(UserRole.CUSTOMER);
        customerRepository.save(customer);
        return "register successful";
    }
    public String signUpWorker(WorkerSignUpDto workerSignUpDto){
        System.out.println("Incoming Worker Role: " + workerSignUpDto.getWorkerRole());

        Worker worker=new Worker();
        Optional<Worker> worker1=workerRepository.findByUserName(workerSignUpDto.getUserName());
        Optional<Worker> worker2=workerRepository.findByNationalityNumber(workerSignUpDto.getNationalityNumber());
        if(worker1.isPresent())
            throw new IllegalArgumentException("this username is used please enter another username");
        if(worker2.isPresent())
            throw new IllegalArgumentException("this nationality number is used please enter another username");
        if(workerDeletedRepository.existsById(workerSignUpDto.getNationalityNumber()))
            throw new IllegalArgumentException("this nationality is deleted please enter another nationality number");


        String[] parts = workerSignUpDto.getFullName().trim().split("\\s+", 2);
        worker.setFirstName(parts[0]);
        worker.setLastName(parts.length > 1 ? parts[1] : "");
        worker.setUserName(workerSignUpDto.getUserName());
        worker.setPassword(passwordEncoder.encode(workerSignUpDto.getPassword()));
        worker.setWage(workerSignUpDto.getWage());
        worker.setWorkerRole(workerSignUpDto.getWorkerRole());
        worker.setPhoneNumber(workerSignUpDto.getPhoneNumber());
        worker.setNationalityNumber(workerSignUpDto.getNationalityNumber());
        worker.setUserRole(UserRole.WORKER);
        workerRepository.save(worker);
        return "register successful";
    }
    public String encryptAdminPassword(CustomerWorkerAdminLoginDto customerWorkerAdminLoginDto) {
        String inputUsername = customerWorkerAdminLoginDto.getUserName().trim();
        System.out.println("Input username: '" + inputUsername + "'");
        Optional<User> user = userRepository.findByUserName(inputUsername);

        if (user.isPresent()) {
            user.get().setPassword(passwordEncoder.encode(customerWorkerAdminLoginDto.getPassword()));
            userRepository.saveAndFlush(user.get());
            return "password encrypted successfully";
        } else {
            return "admin not found";
        }
    }
    public ResponseEntity<?> login(CustomerWorkerAdminLoginDto customerWorkerAdminLoginDto) {
        Optional<User> user = userRepository.findByUserName(customerWorkerAdminLoginDto.getUserName());

        if (user.isPresent()) {
            if (passwordEncoder.matches(customerWorkerAdminLoginDto.getPassword(), user.get().getPassword())) {
                UserDetails userDetails = new CustomerAdminWorker(user.get());
                String jwtToken = jwtUtilService.generateToken(userDetails);
                String refreshJwtToken = jwtUtilService.generateRefreshToken(userDetails);
                String authority = userDetails.getAuthorities().iterator().next().getAuthority();
                UserRole userRole = UserRole.valueOf(authority.replace("ROLE_", ""));

                LoginResponseDto responseDto = new LoginResponseDto(
                        user.get().getId(),
                        jwtToken,
                        refreshJwtToken,
                        userRole.toString(),
                        user.get().getFirstName()+ " "+user.get().getLastName()


                );

                return ResponseEntity.ok(responseDto);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
    }

    public String forgetPassword(HttpServletRequest request, CustomerWorkerForgetPassword dto) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);
        if (    jwtUtilService.isShortTokenExpired(token)) {
            throw new IllegalArgumentException("Token is expired or invalid");
        }

        // Extract claims
        String username = jwtUtilService.extractUsername(token);
        UserRole role = jwtUtilService.extractUserRole(token);
        // Fetch user by username
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        // Role-based logic
        if (role == UserRole.CUSTOMER) {
            if (dto.getPhoneNumber() == null || dto.getPhoneNumber().isEmpty()) {
                throw new IllegalArgumentException("Phone number is required for customers");
            }

            Customer customer = (Customer) user;
            if (!customer.getPhoneNumber().equals(dto.getPhoneNumber())) {
                throw new IllegalArgumentException("Invalid phone number");
            }

            customer.setPassword(passwordEncoder.encode(dto.getNewPassword()));
            customerRepository.save(customer);
        }
        else if (role == UserRole.WORKER) {
            if (dto.getNationalityNumber() == null || dto.getNationalityNumber().isEmpty()) {
                throw new IllegalArgumentException("Nationality number is required for workers");
            }

            Worker worker = (Worker) user;
            if (!worker.getNationalityNumber().equals(dto.getNationalityNumber())) {
                throw new IllegalArgumentException("Invalid nationality number");
            }

            worker.setPassword(passwordEncoder.encode(dto.getNewPassword()));
            workerRepository.save(worker);
        }


        // Validate input
        if (dto.getNewPassword().isEmpty() || dto.getConfirmPassword().isEmpty()) {
            throw new IllegalArgumentException("Password fields must not be empty");
        }

        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }




        return "Password updated successfully";
    }


    public Map<String, String> getShortToken(String userName) {
        Optional<User> user = userRepository.findByUserName(userName);
        if (user.isEmpty()) {
            throw new UsernameNotFoundException("Invalid user name");
        }

        String token = jwtUtilService.generateShortToken(user.get().getUserName(), user.get().getUserRole());

        return Map.of(
                "shortToken:", token,
                "role:", user.get().getUserRole().name()
        );
    }

}
