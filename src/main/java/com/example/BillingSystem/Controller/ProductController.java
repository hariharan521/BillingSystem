package com.example.BillingSystem.Controller;

import com.example.BillingSystem.Service.ProductService;
import com.example.BillingSystem.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_STAFF')")
    @PostMapping("/add")
    public Product addProduct(@RequestBody Product product){
        return productService.addProduct(product);
    }
@PreAuthorize("hasAnyRole('ADMIN','BILLING_STAFF','WAREHOUSE_STAFF')")
    @GetMapping
    public List<Product> getAllProducts(){
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProducts(@PathVariable Long id){
        return productService.getProductById(id);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product){
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return "Product Deleted Successfully!";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'BILLING_STAFF')")
    @GetMapping("/top-selling")
    public List<Map<String, Object>> getTopSellingProducts() {
        return productService.getTopSellingProducts();
    }
}
