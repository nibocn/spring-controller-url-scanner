package me.nibo.springurlscanner;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;

final class SourceFirstClassSelector {
    private SourceFirstClassSelector() {
    }

    static <T> List<T> select(Collection<Candidate<T>> candidates) {
        LinkedHashMap<String, Candidate<T>> selected = new LinkedHashMap<>();
        for (Candidate<T> candidate : candidates) {
            Candidate<T> existing = selected.get(candidate.qualifiedName());
            if (existing == null || (candidate.projectSource() && !existing.projectSource())) {
                selected.put(candidate.qualifiedName(), candidate);
            }
        }
        return selected.values().stream().map(Candidate::value).toList();
    }

    record Candidate<T>(String qualifiedName, boolean projectSource, T value) {
    }
}
