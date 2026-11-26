package com.example.Backend.service.interfaces;
import com.example.Backend.dto.shop.GetOrderDTO;
import com.example.Backend.dto.shop.OrderRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface IOrderService {

    void createOrder(OrderRequestDTO dto);
    Page<GetOrderDTO> getOrdersForCustomer(

            String search,
            int page,
            int size
    );

    GetOrderDTO getOrder(Long id);
    //Page<GetOrderDTO> getCustomerOrders(Long customerId, Pageable pageable);
    //GetOrderDTO getOrderDetails(Long orderId);
}