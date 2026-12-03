package com.aibuilder.api.catalog;

import com.aibuilder.core.ComponentManifest;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
class ComponentCatalog {

    private final ComponentRepository repository;

    ComponentCatalog(ComponentRepository repository) {
        this.repository = repository;
    }

    List<ComponentManifest> list() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(ComponentManifest::id))
                .toList();
    }

    Optional<ComponentManifest> find(String id) {
        return repository.findById(id);
    }

    boolean create(ComponentManifest manifest) {
        return repository.insert(manifest);
    }
}
