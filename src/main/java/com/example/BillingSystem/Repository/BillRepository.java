package com.example.BillingSystem.Repository;

import com.example.BillingSystem.model.Bill;
import com.example.BillingSystem.model.PaymentMode;
import com.example.BillingSystem.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill,Long> {

    List<Bill> findByCustomerId(Long customerId);

    List<Bill> findByPaymentStatus(PaymentStatus status);


    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE b.createdAt >= :start AND b.createdAt < :end")
    Double getTotalSales(@Param("start") LocalDateTime start,
                         @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(b.pendingAmount), 0) FROM Bill b WHERE b.paymentStatus IN (:pending, :credit)")
    Double getTotalPendingAmount(
            @Param("pending") PaymentStatus pending,
            @Param("credit") PaymentStatus credit);


    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE YEAR(b.createdAt) = :year")
    Double getYearlySales(@Param("year") int year);

    @Query("SELECT COALESCE(SUM(b.pendingAmount), 0) FROM Bill b WHERE YEAR(b.createdAt) = :year")
    Double getYearlyPendingAmount(@Param("year") int year);

    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b " +
            "WHERE MONTH(b.createdAt) = :month AND YEAR(b.createdAt) = :year")
    Double getMonthlySalesByMonth(@Param("month") int month,
                                  @Param("year") int year);

    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE b.paymentMode = :mode")
    Double getSalesByPaymentMode(@Param("mode") PaymentMode mode);

    @Query("SELECT b.productName, SUM(b.quantity) as totalSold " +
            "FROM BillItem b GROUP BY b.productName " +
            "ORDER BY totalSold DESC")
    List<Object[]> getTopSellingProducts();

}

