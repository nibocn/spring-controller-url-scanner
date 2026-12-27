package me.nibo.springurlscanner.compat;

import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileSaverDescriptorCompatTest {
    @Test
    void prefersTwoArgConstructorAndSingleExtensionFilterWhenBothApisExist() {
        FileSaverDescriptorCompat.Resolver<ModernAndLegacyDescriptorStub> resolver =
                FileSaverDescriptorCompat.Resolver.forClass(ModernAndLegacyDescriptorStub.class);

        assertTrue(resolver.usesModernConstructor());
        ModernAndLegacyDescriptorStub descriptor = resolver.create("Export", "Export CSV", "csv");

        assertEquals("modern-2arg", descriptor.constructorPath);
        assertEquals("Export", descriptor.title);
        assertEquals("Export CSV", descriptor.description);
        assertEquals("single", descriptor.filterPath);
        assertEquals(List.of("csv"), descriptor.extensions);
    }

    @Test
    void usesNamedExtensionFilterForMultipleExtensionsOnModernApi() {
        FileSaverDescriptorCompat.Resolver<ModernAndLegacyDescriptorStub> resolver =
                FileSaverDescriptorCompat.Resolver.forClass(ModernAndLegacyDescriptorStub.class);

        ModernAndLegacyDescriptorStub descriptor = resolver.create("Export", "Export Data", "csv", " ", "json");

        assertEquals("modern-2arg", descriptor.constructorPath);
        assertEquals("named", descriptor.filterPath);
        assertEquals("CSV / JSON files", descriptor.filterLabel);
        assertEquals(List.of("csv", "json"), descriptor.extensions);
    }

    @Test
    void fallsBackToLegacyVarargsConstructorWhenModernTwoArgConstructorIsMissing() {
        FileSaverDescriptorCompat.Resolver<LegacyOnlyDescriptorStub> resolver =
                FileSaverDescriptorCompat.Resolver.forClass(LegacyOnlyDescriptorStub.class);

        assertFalse(resolver.usesModernConstructor());
        LegacyOnlyDescriptorStub descriptor = resolver.create("Export", "Export CSV", "csv", "txt");

        assertEquals("Export", descriptor.title);
        assertEquals("Export CSV", descriptor.description);
        assertArrayEquals(new String[]{"csv", "txt"}, descriptor.extensions);
    }

    @Test
    void fallsBackToBaseDescriptorWhenModernConstructorExistsWithoutExtensionFilterMethods() {
        FileSaverDescriptorCompat.Resolver<ModernWithoutFilterStub> resolver =
                FileSaverDescriptorCompat.Resolver.forClass(ModernWithoutFilterStub.class);

        assertTrue(resolver.usesModernConstructor());
        ModernWithoutFilterStub descriptor = resolver.create("Export", "Export CSV", "csv");

        assertEquals("Export", descriptor.title);
        assertEquals("Export CSV", descriptor.description);
    }

    @Test
    void createsRealPlatformFileSaverDescriptor() {
        FileSaverDescriptor descriptor = FileSaverDescriptorCompat.create(
                "Export Spring URLs",
                "Export all scanned Spring URL results as CSV.",
                "csv"
        );

        assertEquals("Export Spring URLs", descriptor.getTitle());
        assertEquals("Export all scanned Spring URL results as CSV.", descriptor.getDescription());
        assertArrayEquals(new String[]{"csv"}, descriptor.getFileExtensions());
    }

    public static class ModernAndLegacyDescriptorStub {
        final String title;
        final String description;
        final String constructorPath;
        String filterPath = "none";
        String filterLabel = "";
        List<String> extensions = List.of();

        public ModernAndLegacyDescriptorStub(String title, String description) {
            this.title = title;
            this.description = description;
            this.constructorPath = "modern-2arg";
        }

        public ModernAndLegacyDescriptorStub(String title, String description, String... extensions) {
            this.title = title;
            this.description = description;
            this.constructorPath = "legacy-varargs";
            this.extensions = List.of(extensions);
        }

        public ModernAndLegacyDescriptorStub withExtensionFilter(String extension) {
            this.filterPath = "single";
            this.extensions = List.of(extension);
            return this;
        }

        public ModernAndLegacyDescriptorStub withExtensionFilter(String label, String... extensions) {
            this.filterPath = "named";
            this.filterLabel = label;
            this.extensions = List.of(extensions);
            return this;
        }
    }

    public static class LegacyOnlyDescriptorStub {
        final String title;
        final String description;
        final String[] extensions;

        public LegacyOnlyDescriptorStub(String title, String description, String... extensions) {
            this.title = title;
            this.description = description;
            this.extensions = extensions;
        }
    }

    public static class ModernWithoutFilterStub {
        final String title;
        final String description;

        public ModernWithoutFilterStub(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }
}
