package com.example.smarteurosupply.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@MappedSuperclass
@Getter
@Setter
@SQLRestriction("is_deleted = false")
public abstract class BaseEntity {

    @Column(name = "is_deleted", nullable = false)
    protected boolean isDeleted = false;
}

