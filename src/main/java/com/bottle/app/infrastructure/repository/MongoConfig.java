package com.bottle.app.infrastructure.repository;

import org.bson.BsonBinarySubType;
import org.bson.types.Binary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.UUID;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(new BinaryToUuidConverter()));
    }

    /**
     * Documents written before {@code uuid-representation=standard} was configured still
     * store their UUID as legacy binary subtype 3. The driver only auto-decodes subtype 4
     * (standard) into {@link UUID}, so subtype 3 values reach Spring Data as raw
     * {@link Binary} and need to be decoded manually here.
     */
    @ReadingConverter
    static class BinaryToUuidConverter implements Converter<Binary, UUID> {
        @Override
        public UUID convert(Binary source) {
            ByteOrder order = source.getType() == BsonBinarySubType.UUID_LEGACY.getValue()
                    ? ByteOrder.LITTLE_ENDIAN
                    : ByteOrder.BIG_ENDIAN;
            ByteBuffer buffer = ByteBuffer.wrap(source.getData()).order(order);
            long mostSignificantBits = buffer.getLong();
            long leastSignificantBits = buffer.getLong();
            return new UUID(mostSignificantBits, leastSignificantBits);
        }
    }

    /**
     * MongoDB matches {@code _id} on exact binary subtype + bytes, before any Spring
     * converter runs. A query built from a {@link UUID} is always encoded as subtype 4
     * (standard), so it never matches a document whose {@code _id} was persisted as
     * legacy subtype 3. Used to build a fallback filter for id-based lookups.
     */
    public static Binary toLegacyBinary(UUID uuid) {
        ByteBuffer buffer = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        return new Binary(BsonBinarySubType.UUID_LEGACY, buffer.array());
    }
}
