package com.screenline.ledger.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.screenline.ledger.model.WatchlistEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class WatchlistRepository {

    private final List<WatchlistEntry> entries;

    public WatchlistRepository(
            ObjectMapper objectMapper,
            @Value("classpath:watchlist.json") Resource watchlistResource) {
        try (InputStream inputStream = watchlistResource.getInputStream()) {
            List<WatchlistEntry> loadedEntries = objectMapper.readValue(
                    inputStream, new TypeReference<>() { });
            validate(loadedEntries);
            this.entries = List.copyOf(loadedEntries);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load watchlist.json", exception);
        }
    }

    public List<WatchlistEntry> entries() {
        return entries;
    }

    private static void validate(List<WatchlistEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalStateException("watchlist.json must contain at least one entry");
        }

        Set<String> ids = new HashSet<>();
        for (WatchlistEntry entry : entries) {
            if (entry == null || isBlank(entry.id()) || isBlank(entry.name()) || isBlank(entry.listType())) {
                throw new IllegalStateException("Each watchlist entry must have an id, name, and listType");
            }
            if (!ids.add(entry.id())) {
                throw new IllegalStateException("Watchlist entry ids must be unique: " + entry.id());
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
