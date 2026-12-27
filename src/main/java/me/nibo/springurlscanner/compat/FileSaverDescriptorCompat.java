package me.nibo.springurlscanner.compat;

import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Compatibility adapter for {@link FileSaverDescriptor} across IntelliJ Platform 2024.1+.
 *
 * <p>IntelliJ Platform 2025.1 deprecated the varargs extension constructor in favor of the
 * two-argument constructor combined with {@code withExtensionFilter(...)}. Resolving and
 * caching {@link MethodHandle} instances once at class load time keeps the plugin binary
 * compatible with 2024.1-2024.3 while preferring the modern API on 2025.1+ without emitting
 * deprecated bytecode references.</p>
 */
public final class FileSaverDescriptorCompat {
    private static final Resolver<FileSaverDescriptor> DEFAULT_RESOLVER =
            Resolver.forClass(FileSaverDescriptor.class);

    private FileSaverDescriptorCompat() {}

    public static @NotNull FileSaverDescriptor create(
            @NotNull String title,
            @NotNull String description,
            @NotNull String... extensions
    ) {
        return DEFAULT_RESOLVER.create(title, description, extensions);
    }

    static @NotNull String formatFilterLabel(@NotNull String... extensions) {
        List<String> upper = new ArrayList<>(extensions.length);
        for (String ext : extensions) {
            upper.add(ext.toUpperCase(Locale.ROOT));
        }
        return String.join(" / ", upper) + " files";
    }

    private static @NotNull String[] normalizeExtensions(String... extensions) {
        if (extensions == null || extensions.length == 0) {
            return new String[0];
        }
        List<String> cleaned = new ArrayList<>(extensions.length);
        for (String ext : extensions) {
            if (ext != null && !ext.isBlank()) {
                cleaned.add(ext.trim());
            }
        }
        return cleaned.toArray(String[]::new);
    }

    static final class Resolver<T> {
        private final Class<T> descriptorClass;
        private final MethodHandle noExtConstructor;
        private final MethodHandle legacyVarargsConstructor;
        private final MethodHandle withSingleExtensionFilter;
        private final MethodHandle withNamedExtensionsFilter;

        private Resolver(
                Class<T> descriptorClass,
                MethodHandle noExtConstructor,
                MethodHandle legacyVarargsConstructor,
                MethodHandle withSingleExtensionFilter,
                MethodHandle withNamedExtensionsFilter
        ) {
            this.descriptorClass = descriptorClass;
            this.noExtConstructor = noExtConstructor;
            this.legacyVarargsConstructor = legacyVarargsConstructor;
            this.withSingleExtensionFilter = withSingleExtensionFilter;
            this.withNamedExtensionsFilter = withNamedExtensionsFilter;
        }

        static <T> @NotNull Resolver<T> forClass(@NotNull Class<T> descriptorClass) {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle noExtCtor = findConstructor(lookup, descriptorClass, String.class, String.class);
            MethodHandle legacyCtor = findConstructor(lookup, descriptorClass, String.class, String.class, String[].class);
            MethodHandle singleFilter = findVirtual(lookup, descriptorClass, "withExtensionFilter", String.class);
            MethodHandle namedFilter = findVirtual(lookup, descriptorClass, "withExtensionFilter", String.class, String[].class);
            return new Resolver<>(descriptorClass, noExtCtor, legacyCtor, singleFilter, namedFilter);
        }

        @NotNull T create(@NotNull String title, @NotNull String description, String... extensions) {
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(description, "description");
            String[] normalized = normalizeExtensions(extensions);

            if (noExtConstructor != null) {
                T descriptor = invokeConstructor(noExtConstructor, title, description);
                return applyExtensionFilter(descriptor, normalized);
            }

            if (legacyVarargsConstructor != null) {
                return invokeLegacyConstructor(legacyVarargsConstructor, title, description, normalized);
            }

            throw new IllegalStateException(
                    "No compatible constructor found for " + descriptorClass.getName()
            );
        }

        boolean usesModernConstructor() {
            return noExtConstructor != null;
        }

        private @NotNull T applyExtensionFilter(@NotNull T descriptor, @NotNull String[] extensions) {
            if (extensions.length == 0) {
                return descriptor;
            }
            try {
                Object result = null;
                if (extensions.length == 1 && withSingleExtensionFilter != null) {
                    result = withSingleExtensionFilter.invoke(descriptor, extensions[0]);
                } else if (withNamedExtensionsFilter != null) {
                    result = withNamedExtensionsFilter.invoke(
                            descriptor,
                            formatFilterLabel(extensions),
                            extensions
                    );
                }
                if (descriptorClass.isInstance(result)) {
                    return descriptorClass.cast(result);
                }
                return descriptor;
            } catch (RuntimeException | Error ex) {
                throw ex;
            } catch (Throwable ex) {
                throw new IllegalStateException(
                        "Failed to apply extension filter on " + descriptorClass.getName(),
                        ex
                );
            }
        }

        private @NotNull T invokeConstructor(@NotNull MethodHandle handle, @NotNull String title, @NotNull String description) {
            try {
                return descriptorClass.cast(handle.invoke(title, description));
            } catch (RuntimeException | Error ex) {
                throw ex;
            } catch (Throwable ex) {
                throw new IllegalStateException(
                        "Failed to construct " + descriptorClass.getName(),
                        ex
                );
            }
        }

        private @NotNull T invokeLegacyConstructor(
                @NotNull MethodHandle handle,
                @NotNull String title,
                @NotNull String description,
                @NotNull String[] extensions
        ) {
            try {
                return descriptorClass.cast(handle.invoke(title, description, extensions));
            } catch (RuntimeException | Error ex) {
                throw ex;
            } catch (Throwable ex) {
                throw new IllegalStateException(
                        "Failed to construct " + descriptorClass.getName() + " with extensions",
                        ex
                );
            }
        }

        private static MethodHandle findConstructor(
                MethodHandles.Lookup lookup,
                Class<?> owner,
                Class<?>... parameterTypes
        ) {
            try {
                return lookup.findConstructor(owner, MethodType.methodType(void.class, parameterTypes)).asFixedArity();
            } catch (NoSuchMethodException | IllegalAccessException ignored) {
                return null;
            }
        }

        private static MethodHandle findVirtual(
                MethodHandles.Lookup lookup,
                Class<?> owner,
                String name,
                Class<?>... parameterTypes
        ) {
            try {
                Method method = owner.getMethod(name, parameterTypes);
                return lookup.unreflect(method).asFixedArity();
            } catch (NoSuchMethodException | IllegalAccessException ignored) {
                return null;
            }
        }
    }
}
