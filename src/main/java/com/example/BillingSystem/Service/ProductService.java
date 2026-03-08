package com.example.BillingSystem.Service;


import com.example.BillingSystem.Repository.ProductRepository;
import com.example.BillingSystem.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public Product addProduct(Product product){
        return productRepository.save(product);
    }
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }
    public Product getProductById(Long id){
        return productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product Not Found"));
    }

    public Product updateProduct(Long id, Product productDetails){

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product Not Found"));

        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setQuantity(productDetails.getQuantity());

        return productRepository.save(product);
    }

    public  void deleteProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product Not Found"));

        productRepository.delete(product);
    }

    public List<Map<String, Object>> getTopSellingProducts() {
        List<Object[]> results = productRepository.getTopSellingProducts();
        List<Map<String, Object>> topProducts = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("productName", row[0]);
            item.put("totalSold", row[1]);
            topProducts.add(item);
        }
        return topProducts;
    }

}
