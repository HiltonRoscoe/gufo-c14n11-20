package com.hiltonroscoe.gufo.c14n1120;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation records. This is the only gate that loads the citation vocabulary.
 * Differing editions are not imported.
 */
class CitationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/c14n#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void citationsPassTheGate() throws Exception {
        Path citations = ROOT.resolve("ontology/citations.ttl");
        String text = Files.readString(citations, StandardCharsets.UTF_8);
        assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xpath10#>"));
        assertTrue(text.contains("Canonical XML Version 2.0"));
        assertTrue(text.contains("24 January 2012"));

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path citation = sibling("gufo-citation", "ontology/gufo-citation.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling repository gufo-markup will not clone or is not checked out: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling repository gufo-citation will not clone or is not checked out: " + citation);

        Path spine = ROOT.resolve("ontology/foundational.ttl");
        var cqs = CqCatalog.read(ROOT.resolve("cq/citations-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        // Load the citation document first so the citation vocabulary is in
        // the import closure. The spine is mapped, not copied in afterwards.
        var gate = new Gate(NS, List.of(citations), List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation),
                new SupportOntology(NS, spine)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
