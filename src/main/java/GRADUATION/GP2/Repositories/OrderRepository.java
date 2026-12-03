package GRADUATION.GP2.Repositories;

import GRADUATION.GP2.Models.Customer;
import GRADUATION.GP2.Models.Order;
import GRADUATION.GP2.Models.OrderStatus;
import GRADUATION.GP2.Models.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order,Integer> {
    Optional<Order> findTopByWorkerAndOrderStatusOrderByOrderCreatedDesc
            (
                    Optional<Worker> worker,

                    OrderStatus orderStatus);

    List<Order> findByWorker_UserName(String workerUserName);

    List<Order> findByWorkerAndRateIsNotNull(Worker worker);

    Optional<Order> findTopByCustomerAndOrderStatusOrderByOrderCreatedDesc(Customer customer, OrderStatus orderStatus);
    Optional<Order> findByCustomer(Customer customer);

    List<Order> findAllByCustomerAndOrderStatusIn(Customer customer, List<OrderStatus> statuses);

    List<Order> findAllByWorkerAndOrderStatus(Worker worker, OrderStatus orderStatus);

    List<Order> findTopByCustomerAndWorkerAndOrderStatusOrderByOrderCreatedDesc(Customer customer, Worker worker, OrderStatus orderStatus);

    List<Order> findByCustomerAndOrderStatusOrderByOrderCreatedDesc(Customer customer, OrderStatus orderStatus);

    List<Order> findByWorkerAndOrderStatusOrderByOrderCreatedDesc(Worker worker, OrderStatus orderStatus);

    List<Order> findAllByCustomerOrderByOrderCreatedDesc(Customer customer);

    Optional<Order> findTopByCustomerOrderByOrderCreatedDesc(Customer customer);

    List<Order> findByWorker(Worker worker);

    List<Order> findAllByOrderStatusIn(List<OrderStatus> statuses);

    Optional<Order> findAByCustomerOrderByOrderCreatedDesc(Customer customer);
    Optional<Order> findTopByCustomerAndOrderStatusInOrderByOrderCreatedDesc(Customer customer, List<OrderStatus> statuses);

    long countByWorker(Worker worker);

    long countByWorkerAndOrderStatus(Worker worker,OrderStatus orderStatus);

    List<Order> findAllByOrderStatusOrderByOrderCreatedDesc(OrderStatus orderStatus);
}
