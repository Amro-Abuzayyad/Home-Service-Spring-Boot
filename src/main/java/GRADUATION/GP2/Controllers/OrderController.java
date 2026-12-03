package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.CustomerRepository;
import GRADUATION.GP2.Repositories.OrderRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import GRADUATION.GP2.Services.FireBaseService;
import GRADUATION.GP2.Services.GoogleMapService;
import GRADUATION.GP2.Services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;
    private final WorkerRepository workerRepository;
    private final GoogleMapService googleMapService;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final FireBaseService fireBaseService;

    public OrderController(OrderService orderService, WorkerRepository workerRepository, GoogleMapService googleMapService, OrderRepository orderRepository, CustomerRepository customerRepository, FireBaseService fireBaseService) {
        this.orderService = orderService;
        this.workerRepository = workerRepository;
        this.googleMapService = googleMapService;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.fireBaseService = fireBaseService;
    }

    @PostMapping("/orderRequest/{workerPublicId}")
    public ResponseEntity<?> orderRequest(
            @PathVariable String workerPublicId,
            @RequestBody Map<String, String> payload) {

        String description = payload.get("description");
        String result = orderService.orderRequest(workerPublicId, description);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/orderRejected")
    public ResponseEntity<?> rejectOrder() {
        String result = orderService.rejectOrder();
        return ResponseEntity.ok(Map.of("message", result));
    }


    @PatchMapping("/cancelOrder/{publicId}")
    public ResponseEntity<?> cancelOrder(@PathVariable String publicId) {
        String result = orderService.cancelOrder(publicId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/orderReceived")
    public ResponseEntity<?> orderReceived() {
        String result = orderService.orderReceived();
        return ResponseEntity.ok(Map.of("message", result));
    }
    @GetMapping("/getPendingOrders")
    public ResponseEntity<List<Map<String, Object>>> getPendingOrdersForWorker() {
        List<Map<String, Object>> orders = orderService.getPendingOrdersForWorker();
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/startOrder")
    public ResponseEntity<?> startOrder() {
        String result = orderService.startOrder();
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/endOrder")
    public ResponseEntity<?> endOrder() {
        String result = orderService.endOrder();
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/reviewOrderWithRate")
    public ResponseEntity<?> reviewOrder(@RequestBody RateDto rateDto) {
        String result = orderService.reviewOrderWithRate(rateDto);
        return ResponseEntity.ok(Map.of("message", result));
    }
    @PostMapping("/reviewOrderWithComment")
    public ResponseEntity<?> reviewOrder(@RequestBody CommentDto commentDto) {
        String result = orderService.reviewOrderWithComment(commentDto);
        return ResponseEntity.ok(Map.of("message", result));
    }



    @PostMapping("/acceptOrder")
    public ResponseEntity<Map<String, String>> acceptOrder(@RequestBody WorkerLocationDto location) {
        String workerUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker = workerRepository.findByUserName(workerUsername);

        if (worker.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Worker not found"));
        }

        Optional<Order> orderOpt = orderRepository.findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc(
                worker, OrderStatus.PENDING
        );

        if (orderOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No pending order found"));
        }

        Order order = orderOpt.get();
        Customer customer = order.getCustomer();



        String fullName = customer.getFirstName() + " " + customer.getLastName();
        String phoneNumber = customer.getPhoneNumber(); // make sure this exists
        String governorate = customer.getCustomerAddress().getGovernorate();
        String zone = customer.getCustomerAddress().getZone();
        String street = customer.getCustomerAddress().getStreetName();
        String description=order.getDescription();

        String destination = String.join(", ", governorate, zone, street

        ,"Jordan");
        String origin = location.getLatitude() + "," + location.getLongitude();
        String eta = googleMapService.getDistance(origin, destination);
        String fc=order.getCustomer().getFcmToken();

        // Update order status and location
        order.setOrderStatus(OrderStatus.ACCEPTED);
        fireBaseService.sendPushNotification(
                fc,
                "Order ACCEPTED",
                "by : " + order.getWorker().getFirstName()+" "+order.getWorker().getLastName()

        );

        order.setWorkerLat(location.getLatitude());
        order.setWorkerLng(location.getLongitude());
        order.setEstimatedArrivalTime(eta);
        order.setWorker(worker.get());
        worker.get().setAvailability(false);
        System.out.println("Origin: " + origin);
        System.out.println("Destination: " + destination);

        System.out.println("ETA: " + eta);


        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "message", "Order Accepted successfully",
                "customerName", fullName,
                "phoneNumber", phoneNumber,
                "description",description,
                "governorate", governorate,
                "zone", zone,
                "streetName", street,
                "eta", eta
        ));
    }

    @GetMapping("/lastStatus")
    public ResponseEntity<?> getLastOrderStatus() {
        String customerUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> customer = customerRepository.findByUserName(customerUserName);

        if (customer.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        List<OrderStatus> validStatuses = List.of(OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.IN_PROGRESS);
        Optional<Order> order = orderRepository.findTopByCustomerAndOrderStatusInOrderByOrderCreatedDesc(customer.get(), validStatuses);

        if (order.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No active orders found"));
        }

        Order order1 = order.get();

        return ResponseEntity.ok(Map.of(
                "status", order1.getOrderStatus().name(),
                "eta", order1.getEstimatedArrivalTime() != null ? order1.getEstimatedArrivalTime() : "N/A",
                "workerName", order1.getWorker() != null
                        ? order1.getWorker().getFirstName() + " " + order1.getWorker().getLastName()
                        : "Not assigned"
        ));
    }
    @GetMapping("/workerOrderDetails")
    public OrderDetailDto workerOrderDetails(){
        return orderService.workerOrderDetails();
    }
    @GetMapping("/customerOrderDetails")
    public OrderDetailDto customerOrderDetails(){
        return orderService.customerOrderDetails();
    }
    @GetMapping("/notifyWorker/{publicId}/{messageContent}")
    public void notifyWorker(@PathVariable String publicId ,@PathVariable String messageContent){
        orderService.notifyWorkerMessageReceived(publicId, messageContent);
    }


}
