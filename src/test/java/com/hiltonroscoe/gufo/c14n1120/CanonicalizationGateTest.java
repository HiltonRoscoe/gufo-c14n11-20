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
 * Domain module. The spine stays free of domain classes.
 * The XPath data-model fragment is not imported.
 */
class CanonicalizationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/c14n#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void canonicalizationPassesTheGate() throws Exception {
        Path domain = ROOT.resolve("ontology/canonicalization.ttl");
        String text = Files.readString(domain, StandardCharsets.UTF_8);
        assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/c14n#> ;"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xpath10#"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/xml#>"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/xmlns#>"));
        assertFalse(text.contains("rdfs:subClassOf xpath:"));
        assertFalse(text.contains("owl:disjointWith xpath:"));
        assertFalse(text.contains("rdfs:range xpath:"));
        assertFalse(text.contains("rdfs:subClassOf xml1:Document"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/citation#>"));
        assertFalse(text.contains("c14n:NodeSet"));
        assertFalse(text.contains("c14n:ElementNode"));
        assertFalse(text.contains("c14n:NamespaceNode"));

        Path alignment = ROOT.resolve("ontology/alignment.ttl");
        String aligned = Files.readString(alignment, StandardCharsets.UTF_8);
        assertFalse(aligned.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xpath10#"));
        assertFalse(aligned.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>"));
        assertTrue(aligned.contains("c14n:OrphanNode markup:alignsWith xpath:ElementNode"));
        assertTrue(aligned.contains("c14n:ApexNode markup:alignsWith xpath:ElementNode"));
        assertTrue(aligned.contains("c14n:VisiblyUtilizedNamespace markup:alignsWith xpath:NamespaceNode"));
        assertTrue(aligned.contains("c14n:CanonicalOctetSequence markup:alignsWith xml1:Document"));
        assertTrue(aligned.contains("c14n:ReadInput markup:alignsWith xpath:NodeSet"));
        assertFalse(aligned.contains("no local subject"));
        assertFalse(aligned.contains("rdfs:subClassOf xpath:"));
        assertTrue(aligned.contains("XML 1.1 lexical regime"));
        assertTrue(aligned.contains("implementation-dependent relative namespace URI"));
        assertTrue(aligned.contains("not defined for XML 1.1"));
        assertTrue(aligned.contains("operation failure on a relative namespace URI"));
        assertTrue(text.contains("not a second node-set class"));

        for (String relative : List.of(
                "ontology/canonicalization.ttl",
                "ontology/canonicalization-abox.ttl",
                "ontology/alignment.ttl",
                "ontology/foundational.ttl",
                "ontology/citations.ttl")) {
            String body = Files.readString(ROOT.resolve(relative), StandardCharsets.UTF_8);
            assertFalse(body.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xpath10#"), relative);
        }

        String questions = Files.readString(ROOT.resolve("cq/canonicalization-cq.ttl"), StandardCharsets.UTF_8);
        assertFalse(questions.contains("expectedCount 0"));

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling repository gufo-markup will not clone or is not checked out: " + markup);

        Path spine = ROOT.resolve("ontology/foundational.ttl");
        var files = List.of(
                domain,
                spine,
                ROOT.resolve("ontology/canonicalization-abox.ttl"),
                alignment);
        var cqs = CqCatalog.read(ROOT.resolve("cq/canonicalization-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(NS, spine),
                new SupportOntology(NS + "canonicalization", domain)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
