package com.example.BillingSystem.Repository;

import com.example.BillingSystem.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {
    Product findByName(String name);
    @Query("SELECT p FROM Product p WHERE p.quantity <= :threshold")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    @Query("SELECT b.productName, SUM(b.quantity) as totalSold " +
            "FROM BillItem b GROUP BY b.productName " +
            "ORDER BY totalSold DESC")
    List<Object[]> getTopSellingProducts();

}
