package com.bottle.app.infrastructure.repository;

import com.bottle.app.domain.BottleRepository;
import com.bottle.app.domain.bottle.Bottle;
import com.bottle.app.domain.bottle.WineType;
import com.bottle.app.infrastructure.repository.entity.BottleEntity;
import com.bottle.app.infrastructure.repository.mapper.BottleRepositoryMapper;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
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
        return findAll(type, null);
    }

    @Override
    public List<Bottle> findAll(WineType type, Boolean archived) {
        Query query = new Query();
        if (type != null) {
            query.addCriteria(Criteria.where("type").is(type));
        }
        if (archived != null) {
            Criteria criteria = Criteria.where("archived");
            query.addCriteria(archived ? criteria.is(true) : criteria.ne(true));
        }
        return bottleRepositoryMapper.toBottleList(mongoTemplate.find(query, BottleEntity.class));
    }

    @Override
    public Optional<Bottle> updateTasting(UUID id, int quantity, String notes, String cuvee) {
        Update update = new Update()
                .set("quantity", quantity)
                .set("notes", notes)
                .set("archived", quantity == 0)
                .set("updateDate", LocalDateTime.now());
        // An omitted cuvée leaves the existing value untouched.
        if (cuvee != null) {
            if (cuvee.isEmpty()) {
                update.unset("cuvee");
            } else {
                update.set("cuvee", cuvee);
            }
        }
        FindAndModifyOptions options = FindAndModifyOptions.options().returnNew(true);
        BottleEntity updated = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(id)), update, options, BottleEntity.class);
        if (updated == null) {
            updated = mongoTemplate.findAndModify(
                    Query.query(Criteria.where("_id").is(MongoConfig.toLegacyBinary(id))),
                    update, options, BottleEntity.class);
        }
        return Optional.ofNullable(updated).map(bottleRepositoryMapper::toBottle);
    }


}
