package com.example.BillingSystem.Controller;


import com.example.BillingSystem.Service.CustomerService;
import com.example.BillingSystem.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PreAuthorize("hasAnyRole('ADMIN' ,'BILLING_STAFF')")
    @PostMapping("/add")
    public Customer addCoustomer(@RequestBody Customer customer){
        return customerService.addCustomer(customer);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomer();
    }


    @PreAuthorize("hasAnyRole('ADMIN' ,'BILLING_STAFF')")
    @GetMapping("/{id}")
    public  Customer getById(@PathVariable Long id){
        return customerService.getCustomerById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/phone/{phone}")
    public Customer getByPhone(@PathVariable String phone) {
        return customerService.getCustomerByPhone(phone);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        return customerService.updateCustomer(id, customer);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/{id}/history")
    public Map<String, Object> getCustomerHistory(@PathVariable Long id) {
        return customerService.getCustomerHistory(id);
    }
}
