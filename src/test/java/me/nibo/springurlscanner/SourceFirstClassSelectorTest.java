package me.nibo.springurlscanner;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SourceFirstClassSelectorTest {
    @Test
    void prefersProjectSourceWhenJarAndProjectContainTheSameClass() {
        List<String> classes = SourceFirstClassSelector.select(List.of(
                new SourceFirstClassSelector.Candidate<>("com.example.OrderController", false, "orders-client.jar"),
                new SourceFirstClassSelector.Candidate<>("com.example.OrderController", true, "project")
        ));

        assertEquals(List.of("project"), classes);
    }

    @Test
    void keepsJarClassWhenNoProjectSourceExistsForTheClass() {
        List<String> classes = SourceFirstClassSelector.select(List.of(
                new SourceFirstClassSelector.Candidate<>("com.example.OrderController", false, "orders-client.jar")
        ));

        assertEquals(List.of("orders-client.jar"), classes);
    }
}
