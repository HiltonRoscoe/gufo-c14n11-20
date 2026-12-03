package com.hiltonroscoe.gufo.c14n1120;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the Event-B source. The test generates the Rodin save.
 * {@link EventBText} reads that save, rejects a formula outside the fragment,
 * and checks the coverage-row guards and actions. The walks check the two
 * laws: a relative namespace URI is reported as operation failure, and the
 * required canonical form excludes comments.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String CLOSURE = "https://hiltonroscoe.com/ns/gufo/c14n#canonicalization";
    private static final String SPINE = "https://hiltonroscoe.com/ns/gufo/c14n#";
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");

    @Test
    void reasonedModulesDoNotNameTheEventBVocabulary() throws Exception {
        for (String file : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/canonicalization.ttl",
                "ontology/canonicalization-abox.ttl",
                "ontology/alignment.ttl",
                "ontology/citations.ttl",
                "ontology/clauses.ttl",
                "ontology/coverage.ttl",
                "cq/foundational-cq.ttl",
                "cq/canonicalization-cq.ttl",
                "cq/citations-cq.ttl")) {
            String text = Files.readString(ROOT.resolve(file), StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file);
            assertFalse(text.contains("eventb/"), file);
        }
    }

    @Test
    void registriesDoNotImportTheClosure() throws Exception {
        try (var paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(text.contains("owl:imports <" + VOCABULARY + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + CLOSURE + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + SPINE + ">"), file.toString());
                Matcher rationales = RATIONALE.matcher(text);
                assertTrue(rationales.find(), file.toString());
                rationales.reset();
                while (rationales.find()) {
                    assertTrue(rationales.group(1).startsWith("event: "), file + " " + rationales.group(1));
                }
            }
        }
    }

    @Test
    void characterFormulasAreRejectedByTheFragment() {
        var concatenation = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment("text \u2254 open+name"));
        assertTrue(concatenation.getMessage().contains("not Event-B text"), concatenation.getMessage());
        var division = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment("octet \u2254 code\u00F764"));
        assertTrue(division.getMessage().contains("not Event-B text"), division.getMessage());
        var inequality = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("prefix\u2260bound"));
        assertTrue(inequality.getMessage().contains("not Event-B text"), inequality.getMessage());
        var disjunction = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("unrendered\u2228different"));
        assertTrue(disjunction.getMessage().contains("not Event-B text"), disjunction.getMessage());
        var negation = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("\u00AC(default\u2208nodeSet)"));
        assertTrue(negation.getMessage().contains("not Event-B text"), negation.getMessage());
    }

    @Test
    void failureRowsMatchTheRodinText() throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb/relative-namespace"));
        String registry = Files.readString(
                ROOT.resolve("eventb/relative-namespace-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(project, registry, "c14n:EventB-");
        for (String id : List.of(
                "c14n:EventB-failure-phase",
                "c14n:EventB-fail",
                "c14n:EventB-fail-flag",
                "c14n:EventB-fail-glue",
                "c14n:EventB-reported")) {
            assertTrue(ids.contains(id), id);
        }

        Map<String, ElementSpec> concrete = components(project.resolve("OperationFailure_flag.bum"));
        assertEquals("phase=failed\u21D4reported=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=ready", "relative\u2208BOOL", "relative=TRUE"),
                concrete.get("fail").guards);
        assertEquals("fail", concrete.get("fail").refines);
        String machine = Files.readString(project.resolve("OperationFailure_flag.bum"), StandardCharsets.UTF_8);
        assertFalse(machine.contains("absolute"));
        State start = apply(new State("ready", false), concrete.get("INITIALISATION").actions);
        assertEquals(new State("ready", false), start);
        assertTrue(enabled(concrete.get("fail"), start));
        State failed = apply(start, concrete.get("fail").actions);
        assertEquals(new State("failed", true), failed);
        assertFalse(enabled(concrete.get("fail"), failed));
        assertTrue(failed.phase.equals("failed") == failed.flag);
    }

    @Test
    void commentRowsMatchTheRodinText() throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb/omit-comments"));
        String registry = Files.readString(
                ROOT.resolve("eventb/omit-comments-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(project, registry, "c14n:EventB-");
        for (String id : List.of(
                "c14n:EventB-exclusion-phase",
                "c14n:EventB-exclude",
                "c14n:EventB-exclude-flag",
                "c14n:EventB-exclude-glue",
                "c14n:EventB-comments-omitted")) {
            assertTrue(ids.contains(id), id);
        }

        Map<String, ElementSpec> concrete = components(project.resolve("OmitComments_flag.bum"));
        assertEquals("phase=omitted\u21D4commentsOmitted=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=ready", "comments\u2208BOOL", "comments=FALSE"),
                concrete.get("exclude").guards);
        assertEquals("exclude", concrete.get("exclude").refines);
        State start = apply(new State("ready", false), concrete.get("INITIALISATION").actions);
        Set<State> seen = new LinkedHashSet<>();
        ArrayDeque<State> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (!seen.add(state)) {
                continue;
            }
            assertTrue(state.phase.equals("omitted") == state.flag, state.toString());
            if (enabled(concrete.get("exclude"), state)) {
                pending.add(apply(state, concrete.get("exclude").actions));
            }
        }
        assertEquals(Set.of(new State("ready", false), new State("omitted", true)), seen);
        String actions = Files.readString(project.resolve("OmitComments_flag.bum"), StandardCharsets.UTF_8);
        assertFalse(actions.contains("open+name"));
    }

    private static boolean enabled(ElementSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208") || guard.endsWith("=TRUE") || guard.endsWith("=FALSE")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions) {
        State current = state;
        for (String action : actions) {
            if (action.startsWith("phase \u2254 ")) {
                current = new State(action.substring("phase \u2254 ".length()), current.flag);
            } else if (action.equals("reported \u2254 FALSE") || action.equals("commentsOmitted \u2254 FALSE")) {
                current = new State(current.phase, false);
            } else if (action.equals("reported \u2254 TRUE") || action.equals("commentsOmitted \u2254 TRUE")) {
                current = new State(current.phase, true);
            } else {
                throw new AssertionError("unparsed action " + action);
            }
        }
        return current;
    }

    private static Map<String, ElementSpec> components(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, ElementSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, ElementSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")
                && element.getTagName().endsWith(".invariant")) {
            specs.put(name, new ElementSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static ElementSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new ElementSpec("", guards, actions, refines);
    }

    private record State(String phase, boolean flag) {
    }

    private record ElementSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
