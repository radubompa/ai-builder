package com.aibuilder.api.catalog;

import com.aibuilder.core.ComponentManifest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
class ComponentRepository {

    private final ConcurrentMap<String, ComponentManifest> manifests = new ConcurrentHashMap<>();

    List<ComponentManifest> findAll() {
        return List.copyOf(manifests.values());
    }

    Optional<ComponentManifest> findById(String id) {
        return Optional.ofNullable(manifests.get(id));
    }

    boolean insert(ComponentManifest manifest) {
        return manifests.putIfAbsent(manifest.id(), manifest) == null;
    }
}
