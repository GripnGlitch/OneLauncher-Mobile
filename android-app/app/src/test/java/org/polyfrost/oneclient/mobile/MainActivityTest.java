package org.polyfrost.oneclient.mobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class MainActivityTest {
    @Test
    public void tapTargetPreferenceIsClampedToAccessibleBounds() {
        assertEquals(48, MainActivity.clampTapTarget(-1));
        assertEquals(48, MainActivity.clampTapTarget(48));
        assertEquals(60, MainActivity.clampTapTarget(60));
        assertEquals(72, MainActivity.clampTapTarget(100));
    }

    @Test
    public void projectLinksOnlyAcceptKnownTypesAndSafeSlugs() {
        assertEquals("https://modrinth.com/mod/example_mod",
                ModrinthProject.projectUrl("mod", "example_mod"));
        assertEquals("https://modrinth.com/modpack/example-pack",
                ModrinthProject.projectUrl("modpack", "example-pack"));
        assertNull(ModrinthProject.projectUrl("unknown", "example-pack"));
        assertNull(ModrinthProject.projectUrl("mod", "example/../../host"));
        assertNull(ModrinthProject.projectUrl("mod", null));
    }
}
