package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import tools.jackson.databind.deser.jdk.NumberDeserializers;

public interface CompanyRepository extends JpaRepository<Company, Integer> {

}
