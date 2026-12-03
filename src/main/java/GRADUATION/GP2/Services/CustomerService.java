package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.OrderRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final WorkerRepository workerRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, WorkerRepository workerRepository, PasswordEncoder passwordEncoder, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.workerRepository = workerRepository;
        this.passwordEncoder = passwordEncoder;
        this.orderRepository = orderRepository;
    }
    public String changePassword(CustomerWorkerChangePassword customerWorkerChangePassword) {
        String customerUserName= SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        if(!customerWorkerChangePassword.getNewPassword().equals(customerWorkerChangePassword.getConfirmNewPassword()))
            throw new IllegalArgumentException("new password doesn't match to confirm password");
        customer.get().setPassword(passwordEncoder.encode(customerWorkerChangePassword.getNewPassword()));
        customerRepository.save(customer.get());
        return "new password saved successful";
    }



    public String changePhoneNumber(PhoneNumberDto phoneNumberDto){
        String customerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        if (customer.isEmpty())
            throw new IllegalArgumentException("customer not found");
        customer.get().setPhoneNumber(phoneNumberDto.getPhoneNumber());
        customerRepository.save(customer.get());
        return "phone number change successfully";
    }
    public String addCustomerAddress(CustomerAddress customerAddress){
        String customerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        if(customer.isEmpty())
            throw new IllegalArgumentException("customer not found");
        customer.get().setCustomerAddress(customerAddress);
        customerRepository.save(customer.get());
        return "address saved successfully";
    }
    public String addVisaCard(Visa visa){
        String customerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        if(customer.isEmpty())
            throw new IllegalArgumentException("customer not found");
        String maskedCard = Visa.maskCardNumber(visa.getCardHolderName());
        visa.setCardHolderName(maskedCard);
       visa.setCustomer(customer.get());
        if (customer.get().getVisa() == null) {
            customer.get().setVisa(new ArrayList<>());
        }
       customer.get().getVisa().add(visa);
        customerRepository.save(customer.get());
        return "visa card add successfully";

    }
    public List<OrderDto> pastOrders() {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);

        if (customer.isEmpty()) {
            return Collections.emptyList();
        }

        List<Order> orders = orderRepository.findAllByCustomerAndOrderStatusIn(
                customer.get(),
                List.of(OrderStatus.COMPLETED, OrderStatus.CANCELED)
        );

        return orders.stream()
                .map(order -> new OrderDto(
                        order.getId(),
                        order.getOrderCreated(),
                        order.getStartTime(),
                        order.getEndTime(),
                        order.getOrderStatus(),
                        order.getWorker(),
                        order.getRate(),
                        order.getCancelledAt(),
                        order.getTotalCost()
                ))
                .collect(Collectors.toList());
    }
    public List<WorkerDto> findByRoleWithSorting(WorkerRole role, String sortBy) {
        List<Worker> workers = workerRepository.findByWorkerRole(role);

        List<WorkerWithRating> workerRatings = workers.stream()
                .map((Worker worker) -> {
                    List<Order> ratedOrders = orderRepository.findByWorkerAndRateIsNotNull(worker);
                    long orderCount = orderRepository.countByWorkerAndOrderStatus(worker,OrderStatus.COMPLETED);
                    double averageRating = ratedOrders.stream()
                            .mapToDouble(Order::getRate)
                            .average()
                            .orElse(0.0);

                    return new WorkerWithRating(worker, averageRating,orderCount);
                }).collect(Collectors.toList());


        // Sort
        workerRatings.sort(Comparator.comparingDouble(WorkerWithRating::getAverageRating).reversed());
        if ("lowest rate".equalsIgnoreCase(sortBy))
            workerRatings.sort(Comparator.comparingDouble(WorkerWithRating::getAverageRating));
        else if ("highest wage".equalsIgnoreCase(sortBy))
            workerRatings.sort(Comparator.<WorkerWithRating>comparingDouble(wr -> wr.getWorker().getWage()).reversed());
        else if ("lowest wage".equalsIgnoreCase(sortBy))
            workerRatings.sort(Comparator.comparingDouble(w -> w.getWorker().getWage()));


        return workerRatings.stream()
                .map(wr -> new WorkerDto(
                        wr.getWorker().getFirstName() + " " + wr.getWorker().getLastName(),
                        wr.getWorker().getWage(),
                        wr.getWorker().getWorkerRole(),
                        wr.getAverageRating(),
                        wr.getWorker().isAvailability(),
                        wr.getWorker().getPublicId(),
                        wr.getOrderCount()

                )).collect(Collectors.toList());
    }
    public WorkerDetailsDto workerProfile(String publicId) {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);
        if (customer.isEmpty())
            throw new IllegalArgumentException("No user found");

        Worker worker = workerRepository.findByPublicId(publicId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found"));

        List<Order> ratedOrders = orderRepository.findByWorkerAndRateIsNotNull(worker);

        double averageRating = ratedOrders.stream()
                .mapToDouble(Order::getRate)
                .average()
                .orElse(0.0);

        List<Review> reviews = ratedOrders.stream()
                .map(order -> new Review(
                        order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName(),
                        order.getRate() != null ? order.getRate() : 0.0,
                         order.getComment()
                ))
                .collect(Collectors.toList());

        return new WorkerDetailsDto(
                worker.getFirstName() + " " + worker.getLastName(),
                worker.getWorkerRole().toString(),
                worker.isAvailability(),
                averageRating,
                worker.getWage(),
                reviews,
                worker.getPublicId()
        );
    }
    public String getOrderStatus(){
        String customerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        List<Order> orders = orderRepository.findAllByCustomerOrderByOrderCreatedDesc(customer.get());

        return orders.stream().map(order -> Map.of(
                "orderId", order.getId(),
                "workerName", order.getWorker().getFirstName()+ ""+order.getWorker().getLastName(),
                "status", order.getOrderStatus().name(),
                "createdAt", order.getOrderCreated().toString()
        )).toList().toString();
    }
    public Integer getCustomerPoint(){
        String customerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer=customerRepository.findByUserName(customerUserName);
        if (customer.isEmpty())
            throw new IllegalArgumentException("no user found");
        return customer.get().getPoint();
    }

}
