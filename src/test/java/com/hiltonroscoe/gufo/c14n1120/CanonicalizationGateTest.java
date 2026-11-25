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
 * XPath 1.0 is imported only as the data-model module.
 */
class CanonicalizationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/c14n#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String XPATH = "https://hiltonroscoe.com/ns/gufo/xpath10#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void canonicalizationPassesTheGate() throws Exception {
        Path domain = ROOT.resolve("ontology/canonicalization.ttl");
        String text = Files.readString(domain, StandardCharsets.UTF_8);
        assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xpath10#data-model>"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/xml#>"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/xmlns#>"));
        assertFalse(text.contains("xpath10#expressions"));
        assertFalse(text.contains("xpath10#location"));
        assertFalse(text.contains("xpath10#functions"));
        assertFalse(text.contains("rdfs:subClassOf xml1:Document"));
        assertFalse(text.contains("rdfs:subClassOf xpath:NodeSet"));
        assertFalse(text.contains("rdfs:subClassOf xpath:StringValue"));
        assertFalse(text.contains("rdfs:subClassOf xpath:OrderedSequence"));
        assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/citation#>"));

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path xpath = sibling("gufo-xpath1.0", "ontology/foundational.ttl");
        Path dataModel = sibling("gufo-xpath1.0", "ontology/data-model.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling repository gufo-markup will not clone or is not checked out: " + markup);
        assertTrue(Files.isRegularFile(xpath), "sibling repository gufo-xpath1.0 will not clone or is not checked out: " + xpath);
        assertTrue(Files.isRegularFile(dataModel), "sibling repository gufo-xpath1.0 will not clone or is not checked out: " + dataModel);

        // The domain document is loaded first so its XPath import is in the
        // closure. Axioms copied in later do not load their imports.
        var files = List.of(
                domain,
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/canonicalization-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        var cqs = CqCatalog.read(ROOT.resolve("cq/canonicalization-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(XPATH, xpath),
                new SupportOntology(XPATH + "data-model", dataModel),
                new SupportOntology(NS + "canonicalization", domain)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
