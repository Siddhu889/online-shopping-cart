package com.onlineshopping.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.onlineshopping.backend.entity.Cart;
import com.onlineshopping.backend.entity.CartItem;
import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.entity.Order;
import com.onlineshopping.backend.entity.OrderItem;
import com.onlineshopping.backend.entity.Payment;
import com.onlineshopping.backend.entity.Product;
import com.onlineshopping.backend.entity.ShippingAddress;

import com.onlineshopping.backend.repository.CartItemRepository;
import com.onlineshopping.backend.repository.CartRepository;
import com.onlineshopping.backend.repository.CustomerRepository;
import com.onlineshopping.backend.repository.OrderItemRepository;
import com.onlineshopping.backend.repository.OrderRepository;
import com.onlineshopping.backend.repository.PaymentRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

@Service
public class CheckoutService {

    @PersistenceContext
    private EntityManager entityManager;

    private final CustomerRepository customerRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ShippingAddressService shippingAddressService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    public CheckoutService(
            CustomerRepository customerRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ShippingAddressService shippingAddressService,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PaymentRepository paymentRepository,
            PaymentService paymentService) {

        this.customerRepository = customerRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.shippingAddressService = shippingAddressService;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int placeOrder(int customerId,
                          ShippingAddress address,
                          String paymentMethod) {

        // 1. Validate customer ID and address.

        if (customerId <= 0 || address == null) {
            return 0;
        }

        // 2. Find the customer.

        Customer customer = customerRepository
                .findById(customerId)
                .orElse(null);

        if (customer == null) {
            return 0;
        }

        // 3. Find the customer's active cart.

        Cart cart = cartRepository
                .findByCustomerAndCartStatus(customer, "Active")
                .orElse(null);

        if (cart == null) {
            return 0;
        }

        // Lock the cart during checkout.

        entityManager.refresh(
                cart, LockModeType.PESSIMISTIC_WRITE);

        // 4. Get cart items.

        List<CartItem> cartItems =
                cartItemRepository.findByCart_CartId(
                        cart.getCartId());

        if (cartItems.isEmpty()) {
            return 0;
        }

        // 5. Calculate total amount and required quantities.

        BigDecimal totalAmount = BigDecimal.ZERO;

        Map<Integer, Long> quantities = new TreeMap<>();

        for (CartItem item : cartItems) {

            if (item.getProduct() == null ||
                    item.getQuantity() == null ||
                    item.getQuantity() <= 0 ||
                    item.getUnitPrice() == null ||
                    item.getUnitPrice().signum() <= 0) {

                return 0;
            }

            Integer productId =
                    item.getProduct().getProductId();

            if (productId == null) {
                return 0;
            }

            quantities.merge(
                    productId,
                    item.getQuantity().longValue(),
                    Long::sum);

            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(
                            item.getQuantity()));

            totalAmount = totalAmount.add(subtotal);
        }

        // 6. Validate simulated payment.

        Payment payment = new Payment();

        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentAmount(totalAmount);

        if (!paymentService.processPayment(payment)) {
            return 0;
        }

        // 7. Check the latest available product stock.

        for (Map.Entry<Integer, Long> entry :
                quantities.entrySet()) {

            Product product = entityManager.find(
                    Product.class, entry.getKey());

            if (product == null) {
                return 0;
            }

            entityManager.refresh(
                    product, LockModeType.PESSIMISTIC_WRITE);

            if (product.getStockQuantity() == null ||
                    product.getStockQuantity() < entry.getValue()) {

                return 0;
            }
        }

        // 8. Save shipping address.

        address.setCustomer(customer);

        int addressId =
                shippingAddressService.saveShippingAddress(address);

        if (addressId <= 0) {
            return 0;
        }

        // 9. Create order.

        LocalDateTime now = LocalDateTime.now();

        String paymentStatus =
                paymentService.getPaymentStatus(paymentMethod);

        Order order = new Order();

        order.setCustomer(customer);
        order.setShippingAddress(address);
        order.setOrderDate(now);
        order.setTotalAmount(totalAmount);
        order.setOrderStatus("confirmed");
        order.setPaymentStatus(paymentStatus);

        Order savedOrder = orderRepository.save(order);

        // 10. Save order items and reduce stock.

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            int quantity = cartItem.getQuantity();

            BigDecimal subtotal = cartItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setSubtotal(subtotal);

            orderItemRepository.save(orderItem);

            // Reduce available product stock.

            int remainingStock =
                    product.getStockQuantity() - quantity;

            product.setStockQuantity(remainingStock);

            if (remainingStock > 0) {

                product.setAvailability("In Stock");

            } else {

                product.setAvailability("Out of Stock");
            }
        }

        // 11. Save payment details.

        payment.setOrder(savedOrder);

        payment.setPaymentStatus(paymentStatus);

        payment.setTransactionId(
                "DEMO-" + java.util.UUID.randomUUID());

        payment.setPaymentDate(now);

        paymentRepository.save(payment);

        // 12. Clear purchased cart items.

        cartItemRepository.deleteAll(cartItems);

        // 13. Update cart modification time.

        cart.setUpdatedAt(now);

        // 14. Return generated order ID.

        return savedOrder.getOrderId();
    }
}