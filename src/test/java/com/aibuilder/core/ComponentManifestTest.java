package com.aibuilder.core;

import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentManifestTest {
    @Test
    void exposesAllManifestFields() {
        var manifest = new ComponentManifest(
                "sample-skill", "Sample Skill", "1.2.3", ComponentType.SKILL, "Sample description");

        assertAll(
                () -> assertEquals("sample-skill", manifest.id()),
                () -> assertEquals("Sample Skill", manifest.name()),
                () -> assertEquals("1.2.3", manifest.version()),
                () -> assertEquals(ComponentType.SKILL, manifest.type()),
                () -> assertEquals("Sample description", manifest.description())
        );
    }

    @Test
    void manifestsWithMatchingFieldsAreEqual() {
        var first = new ComponentManifest("sample", "Sample", "1.0.0", ComponentType.HARNESS, "Example");
        var second = new ComponentManifest("sample", "Sample", "1.0.0", ComponentType.HARNESS, "Example");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void componentTypesMatchTheContract() {
        assertEquals(
                Set.of(ComponentType.SKILL, ComponentType.MCP_SERVER, ComponentType.HARNESS),
                Set.of(ComponentType.values())
        );
    }
}
