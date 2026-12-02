package com.bottle.app.application;

import com.bottle.app.domain.bottle.WineType;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class AgingEstimateService {
    private final List<Reference> references;

    public AgingEstimateService(ObjectMapper mapper) throws IOException {
        try (var input = new ClassPathResource("aging-references.json").getInputStream()) {
            references = mapper.readValue(input, new TypeReference<>() {});
        }
    }

    public Optional<Estimate> estimate(String name, String cuvee, String appellation, int vintage, WineType type) {
        var matches = references.stream()
                .filter(reference -> reference.vintage() == vintage && reference.type() == type)
                .filter(reference -> normalize(reference.name()).equals(normalize(name)))
                .filter(reference -> normalize(reference.cuvee()).equals(normalize(cuvee)))
                .filter(reference -> normalize(appellation).isEmpty()
                        || reference.appellations().stream().anyMatch(value -> normalize(value).equals(normalize(appellation))))
                .toList();

        if (matches.size() != 1 || matches.getFirst().drinkFromYear() < vintage) {
            return Optional.empty();
        }
        var match = matches.getFirst();
        return Optional.of(new Estimate(match.drinkFromYear() - vintage, match.sourceName(), match.sourceUrl()));
    }

    private static String normalize(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .strip();
    }

    private record Reference(
            String name, String cuvee, List<String> appellations, int vintage, WineType type,
            int drinkFromYear, String sourceName, String sourceUrl
    ) {}

    public record Estimate(int agingYears, String sourceName, String sourceUrl) {}
}
