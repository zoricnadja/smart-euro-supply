package com.example.smarteurosupply.repository.product;

import com.example.smarteurosupply.model.product.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
       select o from Order o
       left join fetch o.orderItems
       where o.id = :id
       """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);

     @Query("""
         select distinct o from Order o
         left join fetch o.orderItems
         where o.user.id = :userId
         """)
     java.util.List<Order> findAllByUserIdWithItems(@Param("userId") Long userId);

}
