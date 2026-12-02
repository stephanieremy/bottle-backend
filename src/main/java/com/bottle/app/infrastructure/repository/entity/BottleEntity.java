package com.bottle.app.infrastructure.repository.entity;

import com.bottle.app.domain.bottle.WineRegion;
import com.bottle.app.domain.bottle.WineType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document
public class BottleEntity {

    @Id
    private UUID id;
    private String name;
    private String cuvee;
    private String appellation;
    private WineRegion region;
    private String customRegion;
    private Integer vintage;
    private WineType type;
    private Integer quantity;
    private Double price;
    private Integer agingYears;
    @CreatedDate
    private LocalDateTime creationDate;
    @LastModifiedDate
    private LocalDateTime updateDate;
    private String notes;
    private boolean archived;
}
