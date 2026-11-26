package com.example.Backend.service;

import com.example.Backend.domain.*;

import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.shop.OrderItemRequestDTO;
import com.example.Backend.dto.shop.ItemResponseDTO;
import com.example.Backend.service.interfaces.IOrderService;
import com.example.Backend.dto.shop.OrderRequestDTO;
import com.example.Backend.dto.shop.GetOrderDTO;
import com.example.Backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Lazy;
@Service
public class OrderService implements IOrderService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private FactoryProductionRepository productionRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private AuthService auth;
    @Autowired
    @Lazy
    private OrderService self;

    @Override
    @Transactional // Veoma važno za zahtev 6.5 i 5.6
    //@CacheEvict(value = "customer_orders", key = "#dto.customerId + '-*'", allEntries = false)
    @CacheEvict(value = "customer_orders", allEntries = true)
    public void createOrder(OrderRequestDTO dto) {

        UserAccount customer = userAccountRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Person person = personRepository
                .findByUserAccountActiveEmail(customer.getEmail())
                .orElseThrow(() -> new RuntimeException("Person not found"));

        Company company = companyRepository.findById(dto.getCompanyId()).orElseThrow(() -> new RuntimeException("Company not found"));

        Order order = new Order();
        order.setCustomer(person);
        order.setDeliveryCompany(company);
        order.setOrderDate(LocalDateTime.now());

        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();
/*
        for (OrderItemRequestDTO itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // 1. Provera zaliha u svim magacinima (Zahtev 5.6)
            for(Factory f: product.getFactories())  {
                int totalAvailable = productionRepository.getTotalProducedByFactoryAndProduct(f.getId(),product.getId());
                if (totalAvailable < itemDto.getQuantity()) {
                    // da li je poslednji u listi ako jest e runtime greska nema proizvoda na stanju.. ili alert obican kao
                    // sledece
                }else{
                    // 2. Smanjivanje zaliha u magacinima redom (Logika za Studenta 2)
                    reduceStock(product.getId(), company.getId() , itemDto.getQuantity());
                    //kraj petlje
                }
            }*/
        for (OrderItemRequestDTO itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            boolean stockFound = false;

            for (Factory f : product.getFactories()) {
                Integer available = productionRepository.getTotalProducedByFactoryAndProduct(f.getId(), product.getId());

                // Provera da li uopšte postoji podatak i da li je količina dovoljna
                if (available != null && available >= itemDto.getQuantity()) {
                    reduceStock(product.getId(), f.getId(), itemDto.getQuantity());
                    stockFound = true;
                    break; // Čim nađemo prvu fabriku koja ima dovoljno, izlazimo
                }
            }

            if (!stockFound) {
                throw new RuntimeException("Product unavailable in requested quantity. " + product.getName());
            }

            // 3. Kreiranje stavke porudžbine
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPriceAtOrder(product.getPrice());
            orderItem.setOrder(order);

            orderItems.add(orderItem);
            totalAmount += product.getPrice() * itemDto.getQuantity();
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        // Sačuvaj porudžbinu
        orderRepository.save(order);

        // 4. Generisanje i slanje PDF fakture (Zahtev 5.6)
        emailService.sendInvoicePdf(order);
    }
    /*
    @Override
    public Page<GetOrderDTO> getOrdersForCustomer(

            String search,
            int page,
            int size
    ) {
        Person p = auth.getAuthenticatedUser();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("orderDate").descending()
        );

        Page<Order> orders =
                orderRepository.findByCustomerId(p.getId(), pageable);

        return orders.map(this::toDTO);
    }
    */
    /* rdiloo
    @Override
    @Transactional(readOnly = true)
    public Page<GetOrderDTO> getOrdersForCustomer(
            String search,
            int page,
            int size
    ) {

        Person p = auth.getAuthenticatedUser();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("orderDate").descending()
        );

        Page<Order> orders =
                orderRepository.searchOrders(
                        p.getId(),
                        search == null ? "" : search,
                        pageable
                );

        return orders.map(this::toDTO);
    }*/
    @Override
    @Transactional(readOnly = true)
    public Page<GetOrderDTO> getOrdersForCustomer(String search, int page, int size) {
        Person p = auth.getAuthenticatedUser();

        // Ako korisnik pretražuje nešto specifično, idemo direktno na bazu
        if (search != null && !search.isBlank()) {
            Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
            return orderRepository.searchOrders(p.getId(), search, pageable).map(this::toDTO);
        }

        // Ako samo gleda listu, koristimo keširanu verziju
        return self.getCachedOrders(p.getId(), page, size);
    }

    @Cacheable(
            value = "customer_orders",
            key = "#customerId + '-' + #page + '-' + #size",
            condition = "#page < 2" // Keširamo samo prve dve stranice istorije
    )
    public Page<GetOrderDTO> getCachedOrders(Long customerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        Page<Order> orders = orderRepository.findByCustomerId(customerId, pageable);

        List<GetOrderDTO> dtos = orders.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, orders.getTotalElements());
    }
    @Override
    public GetOrderDTO getOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        return toDTO(order);
    }
    /*
    private void reduceStock(Long productId,Long factoryId, int quantity) {
        FactoryProduction production = productionRepository
                .findFirstByFactoryIdAndProductIdOrderByProductionTimeDesc(factoryId, productId)
                .orElseThrow(() -> new RuntimeException("No production record found for Factory ID: " + factoryId));

        if (production.getQuantity() < quantity) {
            // ili baciš grešku, ili trošiš onoliko koliko ima u tom zapisu
            throw new RuntimeException("The latest production batch in factory " + factoryId + " does not have enough items.");
        }
        System.out.println("Kolicina pre sopinga"+production.getQuantity());
        int updatedQuantity = production.getQuantity() - quantity;
        production.setQuantity(updatedQuantity);
        System.out.println("Kolicinu koju kupujemo "+quantity);
        System.out.println("Kolicina posle sopinga"+updatedQuantity);

        productionRepository.save(production);
        System.out.println(production.toString());
        System.out.println("Stock reduced from the latest batch in factory " + factoryId);
    }*/
    private void reduceStock(Long productId, Long factoryId, int quantity) {
        // Koristimo novu metodu koja radi PESSIMISTIC_WRITE lock
        FactoryProduction production = productionRepository
                .findLatestForUpdate(factoryId, productId)
                .orElseThrow(() -> new RuntimeException("No production record found for Factory ID: " + factoryId));

        if (production.getQuantity() < quantity) {
            throw new RuntimeException("Not enough items in the latest batch. Factory: " + factoryId);
        }

        int updatedQuantity = production.getQuantity() - quantity;
        System.out.println(production.getQuantity()+" - " + quantity +" = "+updatedQuantity);
        production.setQuantity(updatedQuantity);

        // Save će proći, a lock će se osloboditi tek kad se završi cela metoda createOrder
        productionRepository.save(production);
    }
    private GetOrderDTO toDTO(Order order) {

        GetOrderDTO dto = new GetOrderDTO();

        dto.setId(order.getId());

        dto.setCompanyName(
                order.getDeliveryCompany().getName()
        );

        dto.setOrderDate(order.getOrderDate());

        dto.setTotalAmount(order.getTotalAmount());

        int totalItems =
                order.getItems()
                        .stream()
                        .mapToInt(OrderItem::getQuantity)
                        .sum();

        List<ItemResponseDTO> items =
                order.getItems()
                        .stream()
                        .map(this::toItemDTO)
                        .toList();
        dto.setItems(items);

        return dto;
    }
    private ItemResponseDTO toItemDTO(OrderItem item) {

        ItemResponseDTO dto =
                new ItemResponseDTO();

        dto.setProductName(
                item.getProduct().getName()
        );

        dto.setQuantity(
                item.getQuantity()
        );

        dto.setPrice(
                item.getPriceAtOrder()
        );

        return dto;
    }
}
