package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.OrderRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final FireBaseService fireBaseService;
    private final WorkerRepository workerRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, FireBaseService fireBaseService,
                        WorkerRepository workerRepository, CustomerRepository customerRepository ) {
        this.orderRepository = orderRepository;
        this.fireBaseService = fireBaseService;
        this.workerRepository = workerRepository;
        this.customerRepository = customerRepository;
    }

    public String orderRequest(String workerPublicId,String description) {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);
        Optional<Worker> worker = workerRepository.findByPublicId(workerPublicId);

        if (customer.isEmpty() || worker.isEmpty()) {
            return "Customer or worker not found.";
        }

        if (customer.get().getCustomerAddress() == null)
            return "Please enter your address";

        if (worker.get().isAvailability()) {
            Order order = new Order();
            order.setDescription(description);
            order.setCustomer(customer.get());
            order.setWorker(worker.get());
            order.setOrderStatus(OrderStatus.PENDING);
            order.setOrderCreated(LocalDateTime.now());

            orderRepository.save(order);

            String fcmToken = worker.get().getFcmToken();
            System.out.println("FCM Token for worker: " + fcmToken);
            if (fcmToken != null && !fcmToken.trim().isEmpty()) {
                fireBaseService.sendPushNotification(
                        fcmToken,
                        "New Order",
                        "From: " + customer.get().getFirstName() + " " + customer.get().getLastName() +
                                "\nAddress: " + customer.get().getCustomerAddress().getGovernorate() + " " +customer.get().getCustomerAddress().getZone()+
                                "\nStatus: " + order.getOrderStatus()
                );
            } else {
                System.out.println("there are error please try again later");
            }

            return "Order sent successfully";
        } else {
            return "Worker is currently busy";
        }
    }



    public String rejectOrder() {
        String workerUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(workerUsername);

        if (worker.isEmpty()) {
            return "Worker not found";
        }

        Optional<Order> order = orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(
                worker, OrderStatus.PENDING
        );

        if (order.isEmpty()) {
            return "No pending order found";
        }
        String fc=order.get().getCustomer().getFcmToken();
        if (fc != null && !fc.trim().isEmpty()) {
            System.out.println("FCM Token for customer: " + fc);

            fireBaseService.sendPushNotification(
                    fc,
                    "Order Rejected",
                    "From: " + worker.get().getFirstName() + " " + worker.get().getLastName() +
                            "\nStatus: " + "rejected"
            );
        } else {
            System.out.println("there are error please try again later");
        }

        order.get().setOrderStatus(OrderStatus.CANCELED);
        order.get().setCancelledAt(LocalDateTime.now());
        orderRepository.save(order.get());

        return "Order rejected successfully";
    }

    public List<Map<String, Object>> getPendingOrdersForWorker() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(username);

        if (worker.isEmpty()) throw new RuntimeException("Worker not found");

        List<Order> orders = orderRepository.findAllByWorkerAndOrderStatus(worker.get(), OrderStatus.PENDING);

        return orders.stream().map(order -> {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("orderId", order.getId());
            orderMap.put("customerName", order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName());
            orderMap.put("description", "Address: " + order.getCustomer().getCustomerAddress().getGovernorate()+ "," + " " +order.getCustomer().getCustomerAddress().getZone());
            orderMap.put("status", "PENDING");
            return orderMap;
        }).collect(Collectors.toList());
    }




    public String cancelOrder(String publicId) {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByPublicId(publicId);

        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);
        if (customer.isEmpty()) {
            return "Customer not found.";
        }


        Optional<Order> orderOptional = orderRepository.findTopByCustomerAndOrderStatusOrderByOrderCreatedDesc(
                customer.get(), OrderStatus.ACCEPTED
        );

        if (orderOptional.isEmpty()) {
            return "No accepted order found for cancellation.";
        }

        Order order = orderOptional.get();
        worker.get().setAvailability(true);

        Duration duration = Duration.between(order.getOrderCreated(), LocalDateTime.now());
        if (duration.getSeconds() > 120) {
            return "Cancellation window expired (more than 2 minutes).";
        }

        String token=worker.get().getFcmToken();
        if (token != null && !token.trim().isEmpty()) {
            fireBaseService.sendPushNotification(
                    token,
                    "Order Canceled",
                    "From: " + customer.get().getFirstName() + " " + customer.get().getLastName() +

                            "\nStatus: " + "Canceled"
            );
        } else {
            System.out.println("there are error please try again later");
        }

        order.setOrderStatus(OrderStatus.CANCELED);
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
        return "Order canceled successfully.";
    }



    public String orderReceived() {
        String workerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(workerUserName);

        if (worker.isEmpty()) {
            return "Worker not found";
        }

        Optional<Order> order = orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(
                worker, OrderStatus.PENDING
        );

        if (order.isEmpty()) {
            return "No pending order found";
        }

        order.get().setOrderStatus(OrderStatus.ACCEPTED);
        orderRepository.save(order.get());
        return "order accepted by worker";
    }
    public Map<String, Object> getLatestOrderStatusForCustomer() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(username);
        if (customer.isEmpty()) throw new RuntimeException("Customer not found");

        Optional<Order> order = orderRepository.findTopByCustomerOrderByOrderCreatedDesc(customer.get());

        if (order.isEmpty()) return Map.of("status", "NONE");

        return Map.of(
                "status", order.get().getOrderStatus().name(),
                "workerName", order.get().getWorker().getFirstName()+ " " +order.get().getWorker().getLastName()
        );
    }


    public String startOrder() {
        String workerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(workerUserName);
        Optional<Order> order = orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(worker,OrderStatus.ACCEPTED);

        if (worker.isEmpty() || order.isEmpty()) {
            return "Invalid worker or order";
        }
        String fc=order.get().getCustomer().getFcmToken();
        if (fc != null && !fc.trim().isEmpty()) {
            System.out.println("FCM Token for customer: " + fc);


            order.get().setStartTime(LocalDateTime.now());
            fireBaseService.sendPushNotification(
                    fc,
                    "Order Started",
                    "Start Time: " + order.get().getStartTime()

            );
        } else {
            System.out.println("there are error please try again later");
        }
            order.get().setOrderStatus(OrderStatus.IN_PROGRESS);
            orderRepository.save(order.get());


            return "Order started successfully";
    }
   public String StartOrder(int id){
       String workerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
       Optional<Worker> worker = workerRepository.findByUserName(workerUserName);
       Optional<Order> order = orderRepository.findById(id);
      if(worker.isEmpty() || order.isEmpty())
          return "invalid worker or order";
      order.get().setOrderStatus(OrderStatus.IN_PROGRESS);
      orderRepository.save(order.get());
      return "order started successfully";


   }


    public String endOrder() {
        String workerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(workerUserName);

        if (worker.isEmpty()) {
            return "Worker not found";
        }

        Optional<Order> orderOpt = orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(
                worker, OrderStatus.IN_PROGRESS);

        if (orderOpt.isEmpty()) {
            return "Order not found or not in progress";
        }

        Order currentOrder = orderOpt.get();

        if (!currentOrder.getWorker().getUserName().equals(worker.get().getUserName())) {
            return "Order does not belong to this worker";
        }

        currentOrder.setEndTime(LocalDateTime.now());
          String fc=currentOrder.getCustomer().getFcmToken();
        fireBaseService.sendPushNotification(
                fc,
                "Order Finished",
                "End Time: " + currentOrder.getEndTime()

        );


        currentOrder.setOrderStatus(OrderStatus.COMPLETED);

        Duration duration = Duration.between(currentOrder.getStartTime(), currentOrder.getEndTime());
        long seconds = duration.getSeconds();

        double hourlyRate = worker.get().getWage();
        double baseCost = (seconds * hourlyRate) / 3600.0;

        double taxRate = currentOrder.getTax();
        double taxAmount = baseCost * taxRate;
        double totalCost = baseCost + taxAmount;
        if(orderOpt.get().getCustomer().getPoint()%30==0){
            currentOrder.setCost(baseCost-(baseCost*0.30));
        }
        else {
            currentOrder.setCost(baseCost);
        }
        currentOrder.setTotalCost(totalCost);

        Customer customer = currentOrder.getCustomer();
        customer.setPoint(customer.getPoint() + 5);

        worker.get().setAvailability(true);

        customerRepository.save(customer);
        workerRepository.save(worker.get());
        orderRepository.save(currentOrder);

        return String.format("Order completed in %d seconds. Total payment: %.2f JD", seconds, totalCost);
    }



    public String reviewOrderWithRate(RateDto rateDto) {
        String customerUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUsername);

        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Customer not found");
        }
        Optional<Order> order = orderRepository.findTopByCustomerAndOrderStatusOrderByOrderCreatedDesc(
                customer.get(), OrderStatus.COMPLETED);

        if (order.isEmpty()) {
            return "No completed order found to review.";
        }
        order.get().setRate(rateDto.getRate());

        orderRepository.save(order.get());

        return "Thank you for your feedback!";
    }
    public String reviewOrderWithComment(CommentDto commentDto) {
        String customerUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUsername);

        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Customer not found");
        }
        Optional<Order> order = orderRepository.findTopByCustomerAndOrderStatusOrderByOrderCreatedDesc(
                customer.get(), OrderStatus.COMPLETED);

        if (order.isEmpty()) {
            return "No completed order found to add comment";
        }
        order.get().setComment(commentDto.getComment());

        orderRepository.save(order.get());

        return "Thank you for your feedback";
    }
    public OrderDetailDto workerOrderDetails(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        Optional<Order> order=orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(Optional.of(worker.get()),OrderStatus.COMPLETED);
        if(!order.get().getWorker().getUserName().equals(worker.get().getUserName()))
            throw new IllegalArgumentException("no matching order");
        if (order.isEmpty())
            throw new IllegalArgumentException("order not found");
        System.out.println(order.get().getCost());
        double cost = order.get().getCost();
        double taxRate = order.get().getTax();
        double taxAmount = cost * taxRate;
        double totalCost = cost + taxAmount;
        return  new OrderDetailDto(order.get().getId(),order.get().getOrderCreated(),order.get().getStartTime(),order.get().getEndTime(),cost,totalCost,taxAmount);
    }
    public OrderDetailDto customerOrderDetails() {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);

        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Customer not found");
        }

        Optional<Order> order = orderRepository.findTopByCustomerAndOrderStatusOrderByOrderCreatedDesc(
                customer.get(), OrderStatus.COMPLETED);

        if (order.isEmpty()) {
            throw new IllegalArgumentException("Order not found");
        }

        if (!order.get().getCustomer().getUserName().equals(customer.get().getUserName())) {
            throw new IllegalArgumentException("No matching order");
        }

        double cost = order.get().getCost();
        double taxRate = order.get().getTax(); // assuming this is the rate (e.g., 0.15)
        double taxAmount = cost * taxRate;
        double totalCost = cost + taxAmount;

        return new OrderDetailDto(
                order.get().getId(),
                order.get().getOrderCreated(),
                order.get().getStartTime(),
                order.get().getEndTime(),
                cost,
                taxRate,
                totalCost
        );
    }
    public void notifyWorkerMessageReceived(String workerPublicId, String messageContent) {
        Optional<Worker> worker = workerRepository.findByPublicId(workerPublicId);

        if (worker.isPresent()) {
            String token = worker.get().getFcmToken();

            if (token != null && !token.trim().isEmpty()) {
                fireBaseService.sendPushNotification(
                        token,
                        "New Message",
                        "Customer sent a message: " + messageContent
                );
            }
        }
    }

public String transferMoneyWithPhoneNumber(String phoneNumber,Double totalAmount){
    String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();

    Optional<Customer> senderCustomer=customerRepository.findByUserName(customerUserName);
    if (senderCustomer.isEmpty()){
        return "customer not authenticate ";
    }
        Optional<Customer> recieverCustomer=customerRepository.findByPhoneNumber(phoneNumber);
    Optional<VisaCard> recieverVisaCard=visaCardRepository.findByCustomer(recieverCustomer);
    Optional<VisaCard> senderVisaCard=visaCardRepository.findByCustomer(senderCustomer);
    if (senderVisaCard.isEmpty())
        return  "not found visa related to this customer";
    if (senderVisaCard.amount < totalAmount)
        return "not enough credit to transfer money ";
    recieverVisaCard.amount+=totalAmount;
    recieverVisaCard.save();
    return "money transfer successfully";


}
}
