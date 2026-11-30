package com.bottle.app.application;

import com.bottle.app.domain.BottleNotFoundException;
import com.bottle.app.domain.BottleRepository;
import com.bottle.app.domain.BottleUseCase;
import com.bottle.app.domain.bottle.Bottle;
import com.bottle.app.domain.bottle.WineType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BottleService implements BottleUseCase {

private final BottleRepository bottleRepository;


    public BottleService(BottleRepository bottleRepository) {
        this.bottleRepository = bottleRepository;
    }

    public Bottle createBottle(Bottle bottle){
        bottle.setId(UUID.randomUUID());
        bottle.setCuvee(normalizeCuvee(bottle.getCuvee()));
        bottle.setArchived(Integer.valueOf(0).equals(bottle.getQuantity()));
        return bottleRepository.save(bottle);
    }

    public Bottle findById(UUID id){
        return bottleRepository.findById(id).orElseThrow(()-> new BottleNotFoundException("Bottle not found."));
    }

    public List<Bottle> findAllBottles(WineType type){
        return bottleRepository.findAll(type);
    }

    public List<Bottle> findAllBottles(WineType type, Boolean archived) {
        return archived == null ? findAllBottles(type) : bottleRepository.findAll(type, archived);
    }

    public Bottle updateTasting(UUID id, int quantity, String notes, String cuvee) {
        return bottleRepository.updateTasting(id, quantity, notes, normalizeCuvee(cuvee))
                .orElseThrow(() -> new BottleNotFoundException("Bottle not found."));
    }

    private String normalizeCuvee(String cuvee) {
        return cuvee == null ? null : cuvee.strip();
    }

}
