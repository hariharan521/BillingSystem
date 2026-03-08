package com.example.BillingSystem.Controller;


import com.example.BillingSystem.Service.PdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {
    @Autowired
    private PdfService pdfService;

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/bill/{billId}")
    public ResponseEntity<byte[]> generateBillPdf(
            @PathVariable Long billId) {
        try {
            byte[] pdf = pdfService.generateBillPdf(billId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment",
                    "bill-" + billId + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdf);

        } catch (Exception e) {
            // ── ADD THIS ──
            e.printStackTrace();
            System.out.println("PDF Error: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }


}
