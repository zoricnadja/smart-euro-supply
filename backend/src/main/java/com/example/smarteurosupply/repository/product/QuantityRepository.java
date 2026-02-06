package com.example.smarteurosupply.repository.product;

import com.example.smarteurosupply.model.product.Quantity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuantityRepository extends JpaRepository<Quantity, Long> {
    Optional<Quantity> findByProductId(Integer productId);
}
