package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import GRADUATION.GP2.Services.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final WorkerRepository workerRepository;
    private final CustomerRepository customerRepository;

    public AdminController( AdminService adminService, WorkerRepository workerRepository, CustomerRepository customerRepository) {

        this.adminService = adminService;
        this.workerRepository = workerRepository;
        this.customerRepository = customerRepository;
    }
    @DeleteMapping("/deleteNationalityNumber/{nationalityNumber}")
    public String deleteNationalityNumber(@PathVariable String nationalityNumber){
           return adminService.deletedWorkerByNationalityNumber(nationalityNumber);
    }

    @GetMapping("/listOfWorker")
    public List<Worker> listOfWorker(){
        return workerRepository.findAll();
    }
    @GetMapping("/dashBoard")
    public AdminDashBoard adminDashBoard(){
        return adminService.adminDashBoard();
    }
    @GetMapping("/listOfWorkers")
    public List<WorkerNameAndWageAndRateDto> listOfWorkers(){
        return adminService.listOfWorkers();
    }
    @GetMapping("/listOfWorkerTickets")
    public List<TicketDto> listOfWorkerTicket(){
        return adminService.workerTicket();
    }
    @GetMapping("/listOfCustomerTickets")
    public List<TicketDto> listOfCustomerTicket(){
        return adminService.customerTicket();
    }
    @PatchMapping("/resolveTicket/{id}")
    public void resolveTicket(@PathVariable int id){
        adminService.resolveTicket(id);
    }
    @GetMapping("/orders")
    public List<OrderDetailWithWorkerDto> getOrders(){
        return adminService.findAllOrders();
    }
    @GetMapping("/orders/{id}")

  public OrderDetailWithWorkerDto getSpecificId(@PathVariable Integer id){
        return adminService.getSpecificId(id);
  }

}
