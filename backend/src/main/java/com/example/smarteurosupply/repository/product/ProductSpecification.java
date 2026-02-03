package com.example.smarteurosupply.repository.product;

import com.example.smarteurosupply.dto.product.ProductFilter;
import com.example.smarteurosupply.model.product.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filterBy(ProductFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getSearch() != null && !filter.getSearch().trim().isEmpty()) {
                String searchPattern = "%" + filter.getSearch().toLowerCase() + "%";

                Predicate typePredicate = cb.like(cb.lower(root.get("type")), searchPattern);
                Predicate descriptionPredicate = cb.like(cb.lower(root.get("description")), searchPattern);
                Predicate categoryPredicate = cb.like(cb.lower(root.get("category").get("type")), searchPattern);
                Predicate factoryPredicate = cb.like(cb.lower(root.get("factory").get("name")), searchPattern);

                predicates.add(cb.or(typePredicate, descriptionPredicate, categoryPredicate, factoryPredicate));
            }

            if (filter.getCategoryIds() != null && !filter.getCategoryIds().isEmpty()) {
                predicates.add(root.get("category").get("id").in(filter.getCategoryIds()));
            }

            if (filter.getFactoryIds() != null && !filter.getFactoryIds().isEmpty()) {
                var join = root.join("factories");
                predicates.add(join.get("id").in(filter.getFactoryIds()));
                query.distinct(true);
            }

            if (filter.getIsAvailable() != null) {
                predicates.add(cb.equal(root.get("isAvailable"), filter.getIsAvailable()));
            }

            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }

            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
