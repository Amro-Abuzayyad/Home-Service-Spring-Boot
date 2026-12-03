package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.WorkerRepository;
import GRADUATION.GP2.Services.WorkerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/worker")
public class WorkerController {
    private final WorkerService workerService;
    private final WorkerRepository workerRepository;


    public WorkerController(WorkerService workerService, WorkerRepository workerRepository) {

        this.workerService = workerService;

        this.workerRepository = workerRepository;
    }
    @GetMapping("/dashBoard")
    public ResponseEntity<Map<String, Object>> workerDashBoard() {
        WorkerDashBoard dashboard = workerService.workerDashboard();

        Map<String, Object> response = new HashMap<>();
        response.put("fullName", dashboard.getFullName());
        response.put("reviews", dashboard.getReviews());
        response.put("averageRating", dashboard.getRate());
        response.put("completed", dashboard.getCompleted());
        response.put("pending", dashboard.getPending());
        response.put("canceled", dashboard.getCanceled());
        response.put("phoneNumber", dashboard.getPhoneNumber());
        response.put("wage", dashboard.getWage());

        return ResponseEntity.ok(response);
    }

     @GetMapping("/completedOrders")
    public List<OrderDto> listOfCompletedOrder(){
        return workerService.completedOrder();
     }
    @GetMapping("/canceledOrders")
    public List<CanceledOrderDto> listOfCanceledOrder(){
        return workerService.canceledOrder();
    }
    @PatchMapping("/changePassword")
    public String changePassword(CustomerWorkerChangePassword customerWorkerChangePassword){
        return workerService.changePassword(customerWorkerChangePassword);
    }
    @PatchMapping("/changeAvailability")
    public String changeAvailability(@RequestBody WorkerAvailabilityDto workerAvailabilityDto){
        return workerService.changeAvailability(workerAvailabilityDto);
    }
    @GetMapping("/getAvailability")
    public boolean getAvailability(){
        return workerService.getAvailability();
    }
    @GetMapping("/getPendingOrders")
    public ResponseEntity<Integer> getPendingOrders(){
        return workerService.pendingRequestCount();
    }

    @PostMapping("/saveFcmToken")
    public ResponseEntity<String> saveFcmToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(username);

        if (worker.isPresent()) {
            worker.get().setFcmToken(token);
            workerRepository.save(worker.get());
            return ResponseEntity.ok("Token saved");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Worker not found");
        }


    }
    @PatchMapping("/changePhoneNumber")
    public String changePhoneNumber(@RequestBody PhoneNumberDto phoneNumberDto){
        return workerService.changePhoneNumber(phoneNumberDto);
    }
    @PatchMapping("/changeWage")
    public String changeWage(@RequestBody WorkerWageDto workerWageDto){
        return workerService.changeWage(workerWageDto);
    }

    }
