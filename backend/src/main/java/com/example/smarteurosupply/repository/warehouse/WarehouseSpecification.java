package com.example.smarteurosupply.repository.warehouse;

import com.example.smarteurosupply.dto.warehouse.WarehouseFilter;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class WarehouseSpecification {

    public static Specification<Warehouse> filterBy(WarehouseFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getSearch() != null && !filter.getSearch().trim().isEmpty()) {
                String searchPattern = "%" + filter.getSearch().toLowerCase() + "%";

                Predicate namePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        searchPattern
                );

                Predicate addressPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address")),
                        searchPattern
                );

                Predicate cityPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("city").get("name")),
                        searchPattern
                );

                Predicate countryPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("country").get("name")),
                        searchPattern
                );

                predicates.add(criteriaBuilder.or(
                        namePredicate,
                        addressPredicate,
                        cityPredicate,
                        countryPredicate
                ));
            }

            if (filter.getCountryIds() != null && !filter.getCountryIds().isEmpty()) {
                predicates.add(root.get("country").get("id").in(filter.getCountryIds()));
            }

            if (filter.getCityIds() != null && !filter.getCityIds().isEmpty()) {
                predicates.add(root.get("city").get("id").in(filter.getCityIds()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}