package com.bottle.app.infrastructure.api.controller;

import com.bottle.app.application.AgingEstimateService;
import com.bottle.app.domain.BottleUseCase;
import com.bottle.app.infrastructure.api.BottleDTO;
import com.bottle.app.infrastructure.api.mapper.BottleMapper;
import com.bottle.app.domain.bottle.WineType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("bottle")
public class BottleController {

    private final BottleUseCase bottleUseCase;
    private final BottleMapper bottleMapper;
    private final AgingEstimateService agingEstimateService;

    public BottleController(BottleUseCase bottleUseCase, BottleMapper bottleMapper, AgingEstimateService agingEstimateService) {
        this.bottleUseCase = bottleUseCase;
        this.bottleMapper = bottleMapper;
        this.agingEstimateService = agingEstimateService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BottleDTO saveBottle(@RequestBody BottleDTO bottleDTO) {
        if (bottleDTO.agingYears() != null && bottleDTO.agingYears() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aging years must be zero or greater.");
        }
        return bottleMapper.toBottleDTO(
                bottleUseCase.createBottle(bottleMapper.toBottle(bottleDTO))
        );
    }

    @PostMapping("aging-estimate")
    public ResponseEntity<AgingEstimateService.Estimate> estimateAging(@RequestBody AgingEstimateRequest request) {
        if (request.name() == null || request.name().isBlank() || request.vintage() <= 0 || request.type() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, vintage and wine type are required.");
        }
        return agingEstimateService.estimate(request.name(), request.cuvee(), request.appellation(), request.vintage(), request.type())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    public record AgingEstimateRequest(String name, String cuvee, String appellation, int vintage, WineType type) {}

    @GetMapping("{id}")
    public BottleDTO getBottle(@PathVariable UUID id){
      return  bottleMapper.toBottleDTO(bottleUseCase.findById(id));
    }

    @GetMapping()
    public List<BottleDTO> getAllBottles(@RequestParam(required = false) WineType type,
                                         @RequestParam(required = false) Boolean archived) {
        return bottleMapper.toBottleDTOList(bottleUseCase.findAllBottles(type, archived));
    }

    @PatchMapping("{id}/tasting")
    public BottleDTO updateTasting(@PathVariable UUID id, @RequestBody TastingUpdate request) {
        if (request.quantity() == null || request.quantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be zero or greater.");
        }
        return bottleMapper.toBottleDTO(
                bottleUseCase.updateTasting(id, request.quantity(), request.notes(), request.cuvee()));
    }

    public record TastingUpdate(Integer quantity, String notes, String cuvee) {}


}
