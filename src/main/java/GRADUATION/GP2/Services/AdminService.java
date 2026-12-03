package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.*;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private final WorkerRepository workerRepository;
    private final CustomerRepository customerRepository;
    private final WorkerDeletedRepository workerDeletedRepository;
    private final TicketRepository ticketRepository;
    private final OrderRepository orderRepository;


    public AdminService(WorkerRepository workerRepository, CustomerRepository customerRepository, AdminRepository adminRepository, WorkerDeletedRepository workerDeletedRepository, TicketRepository ticketRepository, OrderRepository orderRepository) {
        this.workerRepository = workerRepository;
        this.customerRepository = customerRepository;

        this.workerDeletedRepository = workerDeletedRepository;
        this.ticketRepository = ticketRepository;
        this.orderRepository = orderRepository;
    }
    public String deletedWorkerByNationalityNumber(String nationalityNumber){
        Optional<Worker> worker=workerRepository.findByNationalityNumber(nationalityNumber);
        if(!worker.isPresent())
            throw new IllegalArgumentException("no worker found for this nationality number");
        else {
            List<Order> orders=orderRepository.findByWorker(worker.get());
            List<Ticket> tickets=ticketRepository.findByUser_UserRole(UserRole.WORKER);
            ticketRepository.deleteAll(tickets);
            orderRepository.deleteAll(orders);
            workerRepository.delete(worker.get());

            workerDeletedRepository.save(new WorkerDeleted(nationalityNumber));
            return "nationality number deleted successful";
        }
    }
    public List<Worker> findAllByRole(WorkerRole workerRole){
        return  (List<Worker>) workerRepository.findByWorkerRole(workerRole);
    }

    public Optional<Worker> findWorkerById(Integer id){
             try {
                 return workerRepository.findById(id);
             }
             catch (Exception exception){
                 throw new IllegalArgumentException("no worker found by this id");
             }

    }

     public List<Customer> findAllCustomer(){
        return customerRepository.findAll();
     }

     public Optional<Customer> findCustomerById(Integer id){
        try {
            return customerRepository.findById(id);
        }
        catch (Exception exception){
            throw new IllegalArgumentException("no customer found by this id");
        }
    }
    public List<OrderDetailWithWorkerDto> findAllOrders(){
        List<Order> orders = orderRepository.findAllByOrderStatusIn(
                List.of(OrderStatus.COMPLETED, OrderStatus.CANCELED)
        );

        return orders.stream()
                .map(order -> new OrderDetailWithWorkerDto(
                        order.getId(),
                        order.getCustomer().getId(),
                        order.getWorker().getId(),
                        order.getCustomer().getFirstName()+" "+order.getCustomer().getLastName(),
                        order.getWorker().getFirstName()+" "+order.getWorker().getLastName(),
                        order.getOrderCreated(),
                        order.getStartTime(),
                        order.getEndTime(),
                        order.getOrderStatus(),
                        order.getRate(),
                        order.getCancelledAt(),
                        order.getTotalCost()
                ))
                .collect(Collectors.toList());
    }

    public String numberOfComplaints(){
        int closedTicket=ticketRepository.countByTicketStatus(TicketStatus.CLOSED);
        int openTicket=ticketRepository.countByTicketStatus(TicketStatus.OPEN);

        return  "number of closed ticket"+ " "+closedTicket +"number of open ticket"+" "+openTicket;

    }
    public long numberOfCustomers(){
        return customerRepository.count();
    }
    public long numberOfWorkers(){
        return workerRepository.count();
    }
    public AdminDashBoard adminDashBoard() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<Customer> customer = customerRepository.findByUserName(username);
        Optional<Worker> worker = workerRepository.findByUserName(username);

        long ticketNumber = ticketRepository.count();
        long customerNumber = customerRepository.count();
        long workerNumber = workerRepository.count();

        String customerName = "";
        String workerName = "";
        List<ReviewDetailDto> reviews = new ArrayList<>();

        if (customer.isPresent()) {
            customerName = customer.get().getFirstName() + " " + customer.get().getLastName();

            List<Order> orders = orderRepository.findByCustomerAndOrderStatusOrderByOrderCreatedDesc(customer.get(), OrderStatus.COMPLETED);

            reviews = orders.stream()
                    .filter(o -> o.getRate() != null && o.getComment() != null)
                    .map(o -> new ReviewDetailDto(
                            o.getCustomer().getFirstName()+" "+o.getCustomer().getLastName(),
                            o.getWorker().getFirstName() + " " + o.getWorker().getLastName(),
                            o.getRate(),
                            o.getComment()
                    ))
                    .collect(Collectors.toList());

        } else if (worker.isPresent()) {
            workerName = worker.get().getFirstName() + " " + worker.get().getLastName();

            List<Order> orders = orderRepository.findByWorkerAndOrderStatusOrderByOrderCreatedDesc(worker.get(), OrderStatus.COMPLETED);

            reviews = orders.stream()
                    .filter(o -> o.getRate() != null && o.getComment() != null)
                    .map(o -> new ReviewDetailDto(
                            o.getCustomer().getFirstName() + " " + o.getCustomer().getLastName(),
                            o.getWorker().getFirstName()+" "+o.getWorker().getLastName(),
                            o.getRate(),
                            o.getComment()
                    ))
                    .collect(Collectors.toList());

        } else {
            // Admin fallback: fetch all reviews
            List<Order> allOrders = orderRepository.findAllByOrderStatusOrderByOrderCreatedDesc(OrderStatus.COMPLETED);

            reviews = allOrders.stream()
                    .filter(o -> o.getRate() != null && o.getComment() != null)
                    .map(o -> new ReviewDetailDto(
                            o.getCustomer().getFirstName() + " " + o.getCustomer().getLastName(),
                            o.getWorker().getFirstName() + " " + o.getWorker().getLastName(),
                            o.getRate(),
                            o.getComment()
                    ))
                    .limit(10)
                    .collect(Collectors.toList());
        }

        return new AdminDashBoard(customerName, workerName, reviews, ticketNumber, workerNumber, customerNumber);
    }


    public List<WorkerNameAndWageAndRateDto> listOfWorkers() {
        List<Worker> workers = workerRepository.findAll();

        return workers.stream().map(worker -> {
            List<Order> orders = orderRepository.findByWorker_UserName(worker.getUserName());
            if (orders == null) orders = new ArrayList<>();
            double averageRating = orders.stream().filter(order -> order.getRate()!=null)
                    .mapToDouble(Order::getRate)
                    .average()
                    .orElse(0.0);

            return new WorkerNameAndWageAndRateDto(
                    worker.getFirstName(),
                    worker.getLastName(),
                    worker.getWage(),
                    averageRating,
                    worker.getNationalityNumber()
            );
        }).collect(Collectors.toList());
    }
    public Integer numberOfCustomerTicket(){
        return ticketRepository.countByUser_UserRole(UserRole.CUSTOMER);
    }
    public Integer numberOfWorkerTicket(){
        return ticketRepository.countByUser_UserRole(UserRole.WORKER);
    }
    public List<TicketDto> customerTicket(){
        List<Ticket> tickets= ticketRepository.findByUser_UserRole(UserRole.CUSTOMER);
        return tickets.stream().map(ticket -> new TicketDto(ticket.getId(),ticket.getUser().getFirstName()+ " " + ticket.getUser().getLastName(),ticket.getTicketStatus(),ticket.getTicketTitle(),ticket.getTicketDescription(),ticket.getUser().getPhoneNumber())).collect(Collectors.toList());
    }
    public List<TicketDto> workerTicket(){
        List<Ticket> tickets= ticketRepository.findByUser_UserRole(UserRole.WORKER);
        return tickets.stream().map(ticket -> new TicketDto(ticket.getId(),ticket.getUser().getFirstName()+ " " + ticket.getUser().getLastName(),ticket.getTicketStatus(),ticket.getTicketTitle(),ticket.getTicketDescription(),ticket.getUser().getPhoneNumber())).collect(Collectors.toList());
    }
    public void resolveTicket(int id) {
        Optional<Ticket> ticket = ticketRepository.findById(id);
        if (ticket.isPresent()) {
            ticket.get().setTicketStatus(TicketStatus.CLOSED);
            ticketRepository.save(ticket.get());
        }
        else
            throw new IllegalArgumentException("Ticket not found with id: " + id);

    }
    public OrderDetailWithWorkerDto getSpecificId(Integer id){
        Optional<Order> order=orderRepository.findById(id);
        if (order.isEmpty())
            throw new IllegalArgumentException("no order id found");
        else return new  OrderDetailWithWorkerDto(
                order.get().getId(),
                order.get().getCustomer().getId(),
                order.get().getWorker().getId(),
                order.get().getCustomer().getFirstName()+" "+order.get().getCustomer().getLastName(),
                order.get().getWorker().getFirstName()+" "+order.get().getWorker().getLastName(),
                order.get().getOrderCreated(),
                order.get().getStartTime(),
                order.get().getEndTime(),
                order.get().getOrderStatus(),
                order.get().getRate(),
                order.get().getCancelledAt(),
                order.get().getTotalCost());
    }
     void getAllAdmin(){
         customerRepository.findAll();
    }

}


