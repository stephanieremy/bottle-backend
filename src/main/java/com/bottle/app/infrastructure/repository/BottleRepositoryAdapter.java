package com.bottle.app.infrastructure.repository;

import com.bottle.app.domain.BottleRepository;
import com.bottle.app.domain.bottle.Bottle;
import com.bottle.app.domain.bottle.WineType;
import com.bottle.app.infrastructure.repository.entity.BottleEntity;
import com.bottle.app.infrastructure.repository.mapper.BottleRepositoryMapper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class BottleRepositoryAdapter implements BottleRepository {

    private final BottleMongoRepository bottleMongoRepository;
    private final BottleRepositoryMapper bottleRepositoryMapper;
    private final MongoTemplate mongoTemplate;

    public BottleRepositoryAdapter(BottleMongoRepository bottleMongoRepository, BottleRepositoryMapper bottleRepositoryMapper, MongoTemplate mongoTemplate) {
        this.bottleMongoRepository = bottleMongoRepository;
        this.bottleRepositoryMapper = bottleRepositoryMapper;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Optional<Bottle> findById(UUID id) {
        Optional<BottleEntity> entity = bottleMongoRepository.findById(id);
        if (entity.isEmpty()) {
            Query legacyQuery = Query.query(Criteria.where("_id").is(MongoConfig.toLegacyBinary(id)));
            entity = Optional.ofNullable(mongoTemplate.findOne(legacyQuery, BottleEntity.class));
        }
        return entity.map(bottleRepositoryMapper::toBottle);
    }

    @Override
    public Bottle save(Bottle bottle) {
        bottleMongoRepository.save(bottleRepositoryMapper.toBottleEntity(bottle));
        return bottle;
    }

    @Override
    public List<Bottle> findAll(WineType type) {
        return bottleRepositoryMapper.toBottleList(bottleMongoRepository.findAllByType(type));
    }


}
