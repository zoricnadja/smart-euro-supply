package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.Factory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactoryRepository extends JpaRepository<Factory, Integer>, JpaSpecificationExecutor<Factory> {
    Optional<Factory> findByName(String name);
}
