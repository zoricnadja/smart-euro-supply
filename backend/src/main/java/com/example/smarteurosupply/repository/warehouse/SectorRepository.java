package com.example.smarteurosupply.repository.warehouse;

import com.example.smarteurosupply.model.warehouse.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectorRepository extends JpaRepository<Sector,Integer> {
}
