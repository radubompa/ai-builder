package com.aibuilder.api.catalog;

import com.aibuilder.core.ComponentManifest;
import com.aibuilder.core.ComponentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ComponentCatalogTest {
    @Test
    void listsByIdAndFindsByExactId() {
        var catalog = new ComponentCatalog(new ComponentRepository());
        var first = manifest("a", "First");
        var last = manifest("z", "Last");

        assertTrue(catalog.list().isEmpty());
        assertTrue(catalog.create(last));
        assertTrue(catalog.create(first));
        assertEquals(List.of(first, last), catalog.list());
        assertEquals(first, catalog.find("a").orElseThrow());
        assertTrue(catalog.find("A").isEmpty());
    }

    @Test
    void concurrentDuplicateInsertKeepsTheWinningManifest() throws Exception {
        var repository = new ComponentRepository();
        var first = manifest("same", "First");
        var second = manifest("same", "Second");
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var firstInsert = executor.submit(() -> {
                start.await();
                return repository.insert(first);
            });
            var secondInsert = executor.submit(() -> {
                start.await();
                return repository.insert(second);
            });
            start.countDown();
            boolean firstWon = firstInsert.get(5, TimeUnit.SECONDS);
            assertNotEquals(firstWon, secondInsert.get(5, TimeUnit.SECONDS));
            var winner = firstWon ? first : second;
            assertEquals(winner, repository.findById("same").orElseThrow());
            assertEquals(List.of(winner), repository.findAll());
        }
    }

    private static ComponentManifest manifest(String id, String name) {
        return new ComponentManifest(id, name, "preview", ComponentType.SKILL, "Sample component");
    }
}
