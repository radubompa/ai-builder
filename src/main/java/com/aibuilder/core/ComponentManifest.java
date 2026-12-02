package com.aibuilder.core;

public record ComponentManifest(
        String id,
        String name,
        String version,
        ComponentType type,
        String description
) {
}
