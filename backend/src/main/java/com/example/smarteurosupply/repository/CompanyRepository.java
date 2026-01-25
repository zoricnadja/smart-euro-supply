package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.Company;
import com.example.smarteurosupply.model.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Integer> {
    Page<Company> findAllByOwnerId(Long ownerId, Pageable pageable);
    Page<Company> findAllByOwnerIdAndStatus(Long ownerId, CompanyStatus status, Pageable pageable);
    Page<Company> findAllByOwnerIdAndStatusNot(Long ownerId, CompanyStatus status, Pageable pageable);
    Page<Company> findAllByStatus(CompanyStatus status, Pageable pageable);
    Page<Company> findAllByStatusNot(CompanyStatus status, Pageable pageable);
}
