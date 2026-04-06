package com.example.BillingSystem.Service;

import com.example.BillingSystem.DTO.BillItemRequest;
import com.example.BillingSystem.DTO.BillRequest;
import com.example.BillingSystem.Repository.BillRepository;
import com.example.BillingSystem.Repository.CustomerRepository;
import com.example.BillingSystem.Repository.ProductRepository;
import com.example.BillingSystem.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BillingService {
    @Autowired
    private BillRepository billRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    public Bill createBill(BillRequest request) {
        System.out.println("Customer Phone received: " + request.getCustomerPhone());
        System.out.println("Customer Name received: " + request.getCustomerName());
        System.out.println("Items received: " + request.getItems());

        // ✅ FIXED - Find customer by phone OR create new customer
        Customer customer = customerRepository
                .findByPhone(request.getCustomerPhone())
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setFullName(
                            request.getCustomerName() != null
                                    && !request.getCustomerName().isEmpty()
                                    ? request.getCustomerName()
                                    : "Walk-in Customer");
                    newCustomer.setPhone(request.getCustomerPhone());
                    newCustomer.setLoyaltyPoints(0.0);
                    newCustomer.setTotalSpent(0.0);
                    newCustomer.setTotalBills(0);
                    System.out.println("Creating new customer: "
                            + newCustomer.getFullName());
                    return customerRepository.save(newCustomer);
                });

        // Update customer name if provided and different
        if (request.getCustomerName() != null
                && !request.getCustomerName().isEmpty()
                && !request.getCustomerName()
                .equals(customer.getFullName())) {
            customer.setFullName(request.getCustomerName());
        }

        Bill bill = new Bill();
        bill.setCustomer(customer);
        bill.setPaymentMode(request.getPaymentMode());

        // ✅ FIXED - Set payment status based on payment mode
        if (request.getPaymentStatus() != null) {
            bill.setPaymentStatus(request.getPaymentStatus());
        } else {
            bill.setPaymentStatus(PaymentStatus.PAID);
        }

        // Step 2 - Build bill items
        List<BillItem> billItems = new ArrayList<>();
        Double subTotal = 0.0;

        for (BillItemRequest itemReq : request.getItems()) {
            Product product = productRepository
                    .findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product Not Found: " + itemReq.getProductId()));

            // Step 3 - Check stock
            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient Stock for: " + product.getName());
            }

            // Step 4 - Build each bill item
            BillItem item = new BillItem();
            item.setBill(bill);
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemReq.getQuantity());
            item.setTotalPrice(product.getPrice() * itemReq.getQuantity());

            // Deduct stock
            product.setQuantity(
                    product.getQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            subTotal += item.getTotalPrice();
            billItems.add(item);
        }

        bill.setItems(billItems);
        bill.setSubTotal(subTotal);

        // Step 6 - Loyalty redemption
        Double loyaltyUsed = 0.0;
        if (Boolean.TRUE.equals(request.getRedeemLoyalty())
                && customer.getLoyaltyPoints() > 0) {
            loyaltyUsed = Math.min(
                    customer.getLoyaltyPoints(), subTotal);
            customer.setLoyaltyPoints(
                    customer.getLoyaltyPoints() - loyaltyUsed);
        }
        bill.setLoyaltyUsed(loyaltyUsed);

        // Step 7 - Grand total
        Double grandTotal = subTotal - loyaltyUsed;
        bill.setGrandTotal(grandTotal);

        // Step 8 - Amount paid
        Double amountPaid = request.getAmountPaid() != null
                ? request.getAmountPaid() : grandTotal;
        bill.setAmountPaid(amountPaid);
        bill.setPendingAmount(grandTotal - amountPaid);

        // Step 9 - Earn 5% loyalty points
        Double pointsEarned = grandTotal * 0.05;
        bill.setPointsEarned(pointsEarned);

        // Update customer stats
        customer.setLoyaltyPoints(
                customer.getLoyaltyPoints() + pointsEarned);
        customer.setTotalSpent(
                customer.getTotalSpent() + grandTotal);
        customer.setTotalBills(
                customer.getTotalBills() + 1);
        customerRepository.save(customer);

        // Step 10 - Generate bill number
        bill.setBillNumber(generateBillNumber());

        Bill savedBill = billRepository.save(bill);
        System.out.println("Bill created successfully: "
                + savedBill.getBillNumber());
        return savedBill;
    }

    // ── UPDATE ──
    public Bill updateBillItems(Long billId,
                                List<BillItemRequest> newItems) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() ->
                        new RuntimeException("Bill not found"));

        for (BillItem oldItem : bill.getItems()) {
            Product product = oldItem.getProduct();
            product.setQuantity(
                    product.getQuantity() + oldItem.getQuantity());
            productRepository.save(product);
        }

        Customer customer = bill.getCustomer();
        customer.setLoyaltyPoints(
                customer.getLoyaltyPoints() - bill.getPointsEarned());
        customer.setTotalSpent(
                customer.getTotalSpent() - bill.getGrandTotal());

        bill.getItems().clear();

        Double subTotal = 0.0;
        List<BillItem> newBillItems = new ArrayList<>();

        for (BillItemRequest itemReq : newItems) {
            Product product = productRepository
                    .findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found: " + itemReq.getProductId()));

            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for: " + product.getName());
            }

            BillItem item = new BillItem();
            item.setBill(bill);
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemReq.getQuantity());
            item.setTotalPrice(
                    product.getPrice() * itemReq.getQuantity());

            product.setQuantity(
                    product.getQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            subTotal += item.getTotalPrice();
            newBillItems.add(item);
        }

        bill.setItems(newBillItems);
        bill.setSubTotal(subTotal);

        Double grandTotal = subTotal - bill.getLoyaltyUsed();
        bill.setGrandTotal(grandTotal);
        bill.setPendingAmount(grandTotal - bill.getAmountPaid());

        Double newPointsEarned = grandTotal * 0.05;
        bill.setPointsEarned(newPointsEarned);
        customer.setLoyaltyPoints(
                customer.getLoyaltyPoints() + newPointsEarned);
        customer.setTotalSpent(
                customer.getTotalSpent() + grandTotal);
        customerRepository.save(customer);

        return billRepository.save(bill);
    }

    // ── DELETE ──
    public String deleteBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() ->
                        new RuntimeException("Bill not found"));

        for (BillItem oldItem : bill.getItems()) {
            Product product = oldItem.getProduct();
            product.setQuantity(
                    product.getQuantity() + oldItem.getQuantity());
            productRepository.save(product);
        }

        Customer customer = bill.getCustomer();
        customer.setLoyaltyPoints(Math.max(0,
                customer.getLoyaltyPoints() - bill.getPointsEarned()));
        customer.setTotalSpent(Math.max(0,
                customer.getTotalSpent() - bill.getGrandTotal()));
        customerRepository.save(customer);

        billRepository.delete(bill);
        return "Bill " + bill.getBillNumber()
                + " deleted successfully";
    }

    // ── GET ALL ──
    public List<Bill> getALLBills() {
        return billRepository.findAll();
    }

    public Bill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Bill not found"));
    }

    public List<Bill> getBillsByCustomer(Long customerId) {
        return billRepository.findByCustomerId(customerId);
    }

    public List<Bill> getPendingBills() {
        return billRepository.findByPaymentStatus(
                PaymentStatus.PENDING);
    }

    public List<Bill> getCreditBills() {
        return billRepository.findByPaymentStatus(
                PaymentStatus.CREDIT);
    }

    // ── SETTLE ──
    public Bill settlePendingPayment(Long billId,
                                     Double amount, PaymentMode mode) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() ->
                        new RuntimeException("Bill Not Found"));

        Double newAmountPaid = bill.getAmountPaid() + amount;
        bill.setAmountPaid(newAmountPaid);

        Double newPending = bill.getGrandTotal() - newAmountPaid;
        bill.setPendingAmount(Math.max(newPending, 0));

        if (bill.getPendingAmount() <= 0) {
            bill.setPaymentStatus(PaymentStatus.PAID);
        }
        bill.setPaymentMode(mode);

        return billRepository.save(bill);
    }

    // ── SALES ──
    public Double getDailySales() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return billRepository.getTotalSales(start, end);
    }

    public Double getMonthlySales() {
        LocalDateTime start = LocalDate.now()
                .withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        return billRepository.getTotalSales(start, end);
    }

    public Double getYearlySales(int year) {
        return billRepository.getYearlySales(year);
    }

    public Double getTotalPendingAmount() {
        return billRepository.getTotalPendingAmount(
                PaymentStatus.PENDING,
                PaymentStatus.CREDIT);
    }

    private String generateBillNumber() {
        long count = billRepository.count() + 1;
        return String.format("BILL-%04d", count);
    }
    // ── TOP SELLING PRODUCTS ──
    public List<Map<String, Object>> getTopSellingProducts() {
        List<Object[]> results = billRepository.getTopSellingProducts();
        List<Map<String, Object>> topProducts = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> product = new HashMap<>();
            product.put("productName", row[0]);
            product.put("totalSold", row[1]);
            product.put("totalRevenue", row[2]);
            topProducts.add(product);
        }
        return topProducts;
    }

}