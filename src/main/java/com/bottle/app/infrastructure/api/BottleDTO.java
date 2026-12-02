package com.bottle.app.infrastructure.api;

import com.bottle.app.domain.bottle.WineRegion;
import com.bottle.app.domain.bottle.WineType;

import java.time.LocalDateTime;
import java.util.UUID;

public record BottleDTO(
        UUID id,
        String name,
        String cuvee,
        String appellation,
        WineRegion region,
        String customRegion,
        int vintage,
        WineType type,
        Integer quantity,
        Double price,
        Integer agingYears,
        LocalDateTime creationDate,
        String notes,
        boolean archived
) {}
