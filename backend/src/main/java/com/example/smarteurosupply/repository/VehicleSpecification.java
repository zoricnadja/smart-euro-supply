package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.dto.vehicle.VehicleFilter;
import com.example.smarteurosupply.model.Vehicle;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class VehicleSpecification {

    public static Specification<Vehicle> filterBy(VehicleFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getSearch() != null && !filter.getSearch().trim().isEmpty()) {
                String searchPattern = "%" + filter.getSearch().toLowerCase() + "%";

                Predicate licensePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("licensePlate")),
                        searchPattern
                );

                Predicate modelPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("model").get("name")),
                        searchPattern
                );

                Predicate brandPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("model").get("brand").get("name")),
                        searchPattern
                );

                predicates.add(criteriaBuilder.or(
                        licensePredicate,
                        modelPredicate,
                        brandPredicate
                ));
            }

            if (filter.getBrandIds() != null && !filter.getBrandIds().isEmpty()) {
                predicates.add(root.get("model").get("brand").get("id").in(filter.getBrandIds()));
            }

            if (filter.getModelIds() != null && !filter.getModelIds().isEmpty()) {
                predicates.add(root.get("model").get("id").in(filter.getModelIds()));
            }

            // weight limit filtering
            if (filter.getMinWeightLimit() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("weightLimit"), filter.getMinWeightLimit()));
            }

            if (filter.getMaxWeightLimit() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("weightLimit"), filter.getMaxWeightLimit()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
