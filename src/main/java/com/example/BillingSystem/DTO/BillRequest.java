package com.example.BillingSystem.DTO;


import com.example.BillingSystem.model.PaymentMode;
import com.example.BillingSystem.model.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class BillRequest {

    @JsonProperty("customerPhone")
    private String customerPhone;

    @JsonProperty("customerName")
    private String customerName;

    @JsonProperty("customerId")
    private Long custmerId;

    @JsonProperty("items")
    private List<BillItemRequest> items;

    @JsonProperty("paymentMode")
    private PaymentMode paymentMode;

    @JsonProperty("paymentStatus")
    private PaymentStatus paymentStatus;

    @JsonProperty("amountPaid")
    private Double amountPaid;

    @JsonProperty("redeemLoyalty")
    private Boolean redeemLoyalty;

}
