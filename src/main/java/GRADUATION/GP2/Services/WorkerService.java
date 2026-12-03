package GRADUATION.GP2.Services;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Repositories.OrderRepository;
import GRADUATION.GP2.Repositories.WorkerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WorkerService {
    private final WorkerRepository workerRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public WorkerService(WorkerRepository workerRepository, OrderRepository orderRepository, PasswordEncoder passwordEncoder) {
        this.workerRepository = workerRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public String uploadWorkerImage(Integer workerId, MultipartFile file) {
        Optional<Worker> optionalWorker = workerRepository.findById(workerId);
        if (optionalWorker.isEmpty()) {
            throw new IllegalArgumentException("Worker not found");
        }

        Worker worker = optionalWorker.get();

        try {
            String uploadDir = "uploads/worker-images/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String filePath = uploadDir + fileName;

            file.transferTo(new File(filePath));
            worker.setProfileImage(filePath);
            workerRepository.save(worker);

            return "Image uploaded successfully.";
        } catch (IOException e) {
            throw new RuntimeException("Error uploading file: " + e.getMessage());
        }
    }

    public String changePassword(CustomerWorkerChangePassword customerWorkerChangePassword) {
        String workerUserName= SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
                throw  new IllegalArgumentException("worker not found");
        if(!customerWorkerChangePassword.getNewPassword().equals(customerWorkerChangePassword.getConfirmNewPassword()))
            throw new IllegalArgumentException("new password doesn't match to confirm password");
        worker.get().setPassword(passwordEncoder.encode(customerWorkerChangePassword.getNewPassword()));
        workerRepository.save(worker.get());
        return "new password saved successful";
    }
    public String changeWorkerType(WorkerRole workerRole){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if(worker.isEmpty())
            throw new IllegalArgumentException("worker not found");
          worker.get().setWorkerRole(workerRole);
        workerRepository.save(worker.get());
        return "worker role change successfully";
    }
    public WorkerDashBoard workerDashboard(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no worker found");
        List<Order> orders=orderRepository.findByWorker_UserName(workerUserName);
        if (orders.isEmpty()) {
            return new WorkerDashBoard(

                    worker.get().getFirstName() + " " + worker.get().getLastName(),
                    new ArrayList<>(),  // no reviews
                    0.0,                // average rating
                    0,                 // completed
                    0,                 // pending
                    0 ,
                    worker.get().getPhoneNumber(),
                    worker.get().getWage()// canceled
            );
        }
        System.out.println("Authenticated username: " + workerUserName);
        System.out.println("Found worker: " + worker.get().getId());



        List<Review> reviews = orders.stream()
                .filter(o -> o.getRate() != null && o.getComment() != null && !o.getComment().trim().isEmpty())

                .map(o -> new Review(
                        o.getCustomer().getFirstName()+ " " +o.getCustomer().getLastName(), // assuming getCustomer() and getFullName()
                         o.getRate(),
                         o.getComment()
                      // optional
                ))
                .collect(Collectors.toList());
        double averageRating = reviews.stream()
                .mapToDouble(Review::getRating)
                .average()
                .orElse(0.0);
        long completedCount = orders.stream()
                .filter(o -> o.getOrderStatus().equals(OrderStatus.COMPLETED))
                .count();

        long pendingCount = orders.stream()
                .filter(o -> o.getOrderStatus().equals(OrderStatus.PENDING))
                .count();
        long canceledCount = orders.stream()
                .filter(o -> o.getOrderStatus().equals(OrderStatus.CANCELED))
                .count();
        return new WorkerDashBoard(

                worker.get().getFirstName() + " " + worker.get().getLastName(),
                reviews,
                averageRating,
                completedCount,
                pendingCount,
                canceledCount,
                worker.get().getPhoneNumber(),
                worker.get().getWage()
        );
    }
    public List<OrderDto> completedOrder(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if(worker.isEmpty())
            throw new IllegalArgumentException( "no user found");
        List<Order> orders=orderRepository.findAllByWorkerAndOrderStatus(worker.get(),OrderStatus.COMPLETED);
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
    public List<CanceledOrderDto> canceledOrder(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if(worker.isEmpty())
            throw new IllegalArgumentException( "no user found");
        List<Order> orders=orderRepository.findAllByWorkerAndOrderStatus(worker.get(),OrderStatus.CANCELED);

        return orders.stream()
                .map(order -> new CanceledOrderDto(
                        order.getId(),
                        order.getOrderCreated(),
                        order.getOrderStatus()

                ))
                .collect(Collectors.toList());

    }
    public String changeAvailability(WorkerAvailabilityDto workerAvailabilityDto){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        worker.get().setAvailability(workerAvailabilityDto.isAvailability());
        workerRepository.save(worker.get());
        return "availability change successfully";

    }
    public boolean getAvailability(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        return worker.get().isAvailability();
    }
    public String changeRole(WorkerRoleDto workerRoleDto){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        worker.get().setWorkerRole(workerRoleDto.getWorkerRole());

        workerRepository.save(worker.get());
        return "role change successfully";
    }
    public String changeWage(WorkerWageDto workerWageDto){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        worker.get().setWage(workerWageDto.getWage());

        workerRepository.save(worker.get());
        return "wage change successfully";
    }
    public ResponseEntity<Integer> pendingRequestCount(){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        List<Order> orders=orderRepository.findAllByWorkerAndOrderStatus(worker.get(),OrderStatus.PENDING);
        return ResponseEntity.ok(Math.toIntExact(orders.stream().count()));

    }
    public String changePhoneNumber(PhoneNumberDto phoneNumberDto){
        String workerUserName=SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Worker> worker=workerRepository.findByUserName(workerUserName);
        if (worker.isEmpty())
            throw new IllegalArgumentException("no user found");
        worker.get().setPhoneNumber(phoneNumberDto.getPhoneNumber());
        workerRepository.save(worker.get());
        return "phone number change successfully";
    }

}

