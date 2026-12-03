package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Services.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerRepository customerRepository;


    public CustomerController(CustomerService customerService, CustomerRepository customerRepository) {
        this.customerService = customerService;
        this.customerRepository = customerRepository;
    }
    @PostMapping("/addAddress")
    public String addAddress(@RequestBody CustomerAddress customerAddress){
        return customerService.addCustomerAddress(customerAddress);
    }
    @PostMapping("/addVisaCard")
    public String addVisaCard(@RequestBody Visa visa){
        return customerService.addVisaCard(visa);
    }

    @GetMapping("/worker/byRole/{workerRole}/{sortBy}")
    public List<WorkerDto> findWorkerByRole(@PathVariable WorkerRole workerRole,@PathVariable String sortBy ){
        return customerService.findByRoleWithSorting(workerRole,sortBy);

    }
    @PatchMapping("/changePassword")
    public String changePassword(@RequestBody CustomerWorkerChangePassword customerWorkerChangePassword){
        return customerService.changePassword(customerWorkerChangePassword);
    }
    @GetMapping("/workerProfile/{publicId}")
    public WorkerDetailsDto workerProfile(@PathVariable String publicId){
        return customerService.workerProfile(publicId);
    }
    @GetMapping("/myOrders")
    public ResponseEntity<?> getCustomerOrders() {
        return ResponseEntity.ok(customerService.getOrderStatus());
    }
    @GetMapping("/profile")
    public ResponseEntity<?> getCustomerProfile() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(username);

        if (customer.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
        }

        Customer c = customer.get();
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", c.getFirstName()+" "+c.getLastName() );
        profile.put("points", c.getPoint());

        return ResponseEntity.ok(profile);
    }
    @PatchMapping("/changePhoneNumber")
 public String changePhoneNumber(@RequestBody PhoneNumberDto phoneNumberDto){
        return customerService.changePhoneNumber(phoneNumberDto);
 }
    @GetMapping("/getPoint")
    public ResponseEntity<Map<String, Object>> getPoint() {
        int point = customerService.getCustomerPoint();
        Map<String, Object> response = new HashMap<>();
        response.put("points", point);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/pastOrders")
    public List<OrderDto> getPastOrder(){
        return customerService.pastOrders();
    }
    @PostMapping("/saveFcmToken")
    public ResponseEntity<String> saveFcmToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        System.out.println("Username: " + username);
        System.out.println(" FCM token received: " + token);

        Optional<Customer> customer = customerRepository.findByUserName(username);

        if (customer.isPresent()) {
            Customer c = customer.get();
            c.setFcmToken(token);
            customerRepository.save(c);
            System.out.println(" Token saved for: " + c.getUserName());
            return ResponseEntity.ok("Token saved");
        } else {
            System.out.println(" Customer not found for: " + username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
        }
    }







}
