package com.bottle.app.domain.bottle;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Bottle {

    @MongoId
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
    private LocalDateTime creationDate;
    private String notes;
    private boolean archived;
}
