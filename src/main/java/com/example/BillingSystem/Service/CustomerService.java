package com.example.BillingSystem.Service;

import com.example.BillingSystem.Repository.BillRepository;
import com.example.BillingSystem.model.Bill;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.example.BillingSystem.Repository.CustomerRepository;
import com.example.BillingSystem.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public Customer addCustomer(Customer customer) {
        if (customerRepository.existsByPhone((customer.getPhone()))) {
            throw new RuntimeException("Customer with this phone number already exists");
        }
        customer.setLoyaltyPoints(0.0);
        customer.setTotalSpent(0.0);

        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomer() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found"));

    }

    public Customer getCustomerByPhone(String phone) {
       return customerRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Coustomer Not Found"));
    }

    public Customer updateCustomer (Long id , Customer details){
        Customer customer = getCustomerById(id);
        customer.setFullName(details.getFullName());
        customer.setPhone(details.getPhone());
        customer.setAddress(details.getAddress());
        return  customerRepository.save(customer);
    }
    // ── Customer Full History ──
    public Map<String, Object> getCustomerHistory(Long customerId) {

        Customer customer = getCustomerById(customerId);

        Map<String, Object> history = new HashMap<>();

        // Customer details
        history.put("customer", customer);

        // All bills
        List<Bill> bills = billRepository.findByCustomerId(customerId);
        history.put("bills", bills);

        // Total bills count
        history.put("totalBills", bills.size());

        // Total spent
        history.put("totalSpent", customer.getTotalSpent());

        // Loyalty points
        history.put("loyaltyPoints", customer.getLoyaltyPoints());

        // Pending amount
        double pendingAmount = bills.stream()
                .mapToDouble(b -> b.getPendingAmount() != null
                        ? b.getPendingAmount() : 0.0)
                .sum();
        history.put("totalPendingAmount", pendingAmount);

        // Paid bills count
        long paidCount = bills.stream()
                .filter(b -> b.getPaymentStatus() ==
                        com.example.BillingSystem.model.PaymentStatus.PAID)
                .count();
        history.put("paidBillsCount", paidCount);

        // Pending bills count
        long pendingCount = bills.stream()
                .filter(b -> b.getPaymentStatus() ==
                        com.example.BillingSystem.model.PaymentStatus.PENDING)
                .count();
        history.put("pendingBillsCount", pendingCount);

        return history;
    }
  }

