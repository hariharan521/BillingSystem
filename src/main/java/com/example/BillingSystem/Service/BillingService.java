package com.example.BillingSystem.Service;


import com.example.BillingSystem.DTO.BillItemRequest;
import com.example.BillingSystem.DTO.BillRequest;
import com.example.BillingSystem.Repository.BillRepository;
import com.example.BillingSystem.Repository.CustomerRepository;
import com.example.BillingSystem.Repository.ProductRepository;
import com.example.BillingSystem.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public Bill createBill(BillRequest request){
        System.out.println("Customer ID received: " + request.getCustmerId());
        System.out.println("Items received: " + request.getItems());
//        step 1 find coustomer
        Customer customer = customerRepository.findById(request.getCustmerId()).orElseThrow(()->
                new RuntimeException("Customer Not Found"));
        Bill bill  = new Bill();
        bill.setCustomer(customer);
        bill.setPaymentMode(request.getPaymentMode());
        bill.setPaymentStatus(request.getPaymentStatus());

//        step 2 build bill items
        List<BillItem> billItems = new ArrayList<>();
        double subTotal =0.0;

        for(BillItemRequest itemReq : request.getItems()){
            Product product = productRepository.findById(itemReq.getProductId()).orElseThrow(()->
                    new RuntimeException("Product Not Found" + itemReq.getProductId()));

            //        step 3 check stock
             if (product.getQuantity() < itemReq.getQuantity()){
                 throw new RuntimeException("Insufficient Stock for : " + product.getName());
             }

//             Step 4 build each bill item

            BillItem item = new BillItem();
             item.setBill(bill);
             item.setProduct(product);
             item.setProductName(product.getName());
             item.setUnitPrice(product.getPrice());
             item.setQuantity(itemReq.getQuantity());
            System.out.println("Item quantity set: " + itemReq.getQuantity());

             item.setTotalPrice(product.getPrice()*itemReq.getQuantity());

             product.setQuantity(product.getQuantity() - itemReq.getQuantity());
             productRepository.save(product);

             subTotal += item.getTotalPrice();
             billItems.add(item);


        }
        bill.setItems(billItems);
        bill.setSubTotal(subTotal);


//        step 6 loyalty redemption

        double loyaltyUsed = 0.0;
        if (Boolean.TRUE.equals(request.getRedeemLoyalty()) && customer.getLoyaltyPoints()>0){
            loyaltyUsed = Math.min(customer.getLoyaltyPoints(),subTotal);
            customer.setLoyaltyPoints(customer.getLoyaltyPoints()-loyaltyUsed);
        }
        bill.setLoyaltyUsed(loyaltyUsed);


//step 7 calculate grand total

        double grandTotal = subTotal-loyaltyUsed;
        bill.setGrandTotal(grandTotal);


//        step 8 amount paid
        double amountPaid = request.getAmountPaid()!=null ? request.getAmountPaid():0.0;
        bill.setAmountPaid(amountPaid);
        bill.setPendingAmount(grandTotal - amountPaid);


//        step 9 eran 5 % loyalty point
        double pointsEarned = grandTotal * 0.05;
        bill.setPointsEarned(pointsEarned);

// Update customer
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsEarned);
        customer.setTotalSpent(customer.getTotalSpent() + grandTotal);
        customerRepository.save(customer);


//        step 10 denr
        bill.setBillNumber(generateBillNumber());

        return billRepository.save(bill);
    }
//update

    public Bill updateBillItems(Long billId, List<BillItemRequest> newItems) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        // Step 1 - Restore old stock back
        for (BillItem oldItem : bill.getItems()) {
            Product product = oldItem.getProduct();
            product.setQuantity(product.getQuantity() + oldItem.getQuantity());
            productRepository.save(product);
        }

        // Step 2 - Remove old loyalty points earned from this bill
        Customer customer = bill.getCustomer();
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() - bill.getPointsEarned());
        customer.setTotalSpent(customer.getTotalSpent() - bill.getGrandTotal());

        // Step 3 - Clear old items
        bill.getItems().clear();

        // Step 4 - Build new items
        double subTotal = 0.0;
        List<BillItem> newBillItems = new ArrayList<>();

        for (BillItemRequest itemReq : newItems) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: "
                            + itemReq.getProductId()));

            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: "
                        + product.getName());
            }

            BillItem item = new BillItem();
            item.setBill(bill);
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemReq.getQuantity());
            item.setTotalPrice(product.getPrice() * itemReq.getQuantity());

            // Deduct new stock
            product.setQuantity(product.getQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            subTotal += item.getTotalPrice();
            newBillItems.add(item);
        }

        // Step 5 - Recalculate totals
        bill.setItems(newBillItems);
        bill.setSubTotal(subTotal);

        double grandTotal = subTotal - bill.getLoyaltyUsed();
        bill.setGrandTotal(grandTotal);
        bill.setPendingAmount(grandTotal - bill.getAmountPaid());

        // Step 6 - Recalculate loyalty points
        double newPointsEarned = grandTotal * 0.05;
        bill.setPointsEarned(newPointsEarned);
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + newPointsEarned);
        customer.setTotalSpent(customer.getTotalSpent() + grandTotal);
        customerRepository.save(customer);

        return billRepository.save(bill);
    }

//    delete

    public String deleteBill(Long billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        // Step 1 - Restore stock back
        for (BillItem oldItem : bill.getItems()) {
            Product product = oldItem.getProduct();
            product.setQuantity(product.getQuantity() + oldItem.getQuantity());
            productRepository.save(product);
        }

        // Step 2 - Remove loyalty points earned from this bill
        Customer customer = bill.getCustomer();
        customer.setLoyaltyPoints(
                Math.max(0, customer.getLoyaltyPoints() - bill.getPointsEarned()));
        customer.setTotalSpent(
                Math.max(0, customer.getTotalSpent() - bill.getGrandTotal()));
        customerRepository.save(customer);

        // Step 3 - Delete bill
        billRepository.delete(bill);

        return "Bill " + bill.getBillNumber() + " deleted successfully";
    }
    public List<Bill> getALLBills(){
        return  billRepository.findAll();
    }

    public  Bill getBillById(Long id){
        return billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

    }
    public List<Bill> getBillsByCustomer(Long customerId) {
        return billRepository.findByCustomerId(customerId);
    }
    public List<Bill> getPendingBills() {
        return billRepository.findByPaymentStatus(PaymentStatus.PENDING);
    }

    public List<Bill> getCreditBills() {
        return billRepository.findByPaymentStatus(PaymentStatus.CREDIT);
    }

    public  Bill settlePendingPayment(Long billId , Double amount , PaymentMode mode){
        Bill bill = billRepository.findById(billId).orElseThrow(()->
                new RuntimeException("Bill Not Found"));

        double newAmountPaid = bill.getAmountPaid() + amount;
        bill.setAmountPaid(newAmountPaid);

        double newPending = bill.getGrandTotal() - newAmountPaid;
        bill.setPendingAmount(Math.max(newPending, 0));

        if (bill.getPendingAmount() <= 0) {
            bill.setPaymentStatus(PaymentStatus.PAID);
        }
        bill.setPaymentMode(mode);

        return billRepository.save(bill);

    }

    public  Double getDailySales(){
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return billRepository.getTotalSales(start,end);
    }


    public Double getMonthlySales() {
        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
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
}
