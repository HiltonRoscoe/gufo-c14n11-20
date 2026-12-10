# gUFO-Canonical XML 1.1 and Exclusive XML Canonicalization 1.0

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/c14n#`. Turtle prefix `c14n`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


Editions in force: Canonical XML Version 1.1, W3C Recommendation 2 May 2008, and Exclusive XML Canonicalization Version 1.0, W3C Recommendation 18 July 2002. No corrigendum or erratum is in force. Canonical XML 1.0 (15 March 2001) is cited and not axiomatized. Canonical XML 2.0, Candidate Recommendation 24 January 2012, is recorded and not axiomatized.

Pinned copies are `references/REC-xml-c14n11-20080502.html` and `references/REC-xml-exc-c14n-20020718.html`. The 1.1 pin rejoins ten heading end tags that the W3C file split across a newline. The exclusive pin is the ISO-8859-1 text encoded as UTF-8. Wording is unchanged. The 15 March 2001 HTML and the 2.0 draft are not pinned. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

```sh
./mvnw test
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the use-rules audit, the competency catalog, clause coverage, and the reference audit. `cq/foundational-cq.ttl` asks that the spine imports gUFO and markup. `cq/canonicalization-cq.ttl` and `cq/citations-cq.ttl` are the later catalogs. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. Sibling checkouts `../gufo-markup` and `../gufo-citation` supply those imports. XML, Namespaces, and XPath are not imported: the XML and Namespaces editions differ, and the XPath data-model fragment carries axioms these recommendations do not share.

Definitions in the Turtle are original wording. `c14n:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    pinned edition (PDF files are gitignored)
ontology/foundational.ttl      Phase 1 spine. Imports gUFO and markup. No domain class
ontology/foundational-abox.ttl Phase 1 examples. Empty: the spine has no domain class
ontology/canonicalization.ttl  the event, the octet sequence, and the roles in this namespace
ontology/canonicalization-abox.ttl  examples for that module
ontology/alignment.ttl         markup:alignsWith. Does not import XML or XPath
ontology/citations.ttl         edition records. The only import of the citation vocabulary
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
eventb/                        Camille developments and Event-B coverage registries
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map
tests are under src/test/java
skills/ontology-inconsistency-triage/
skills/eventb-spec-reading/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.

## Event-B

A classified sentence takes its closure from `https://hiltonroscoe.com/ns/gufo/c14n#canonicalization`. That module imports the spine, and the spine imports gUFO and markup. It does not import XML, Namespaces, XPath, xml:id, XML Base, URI, or the character model. A leaf whose clause number is on no class in that module is one recorded row. The registries import `https://hiltonroscoe.com/ns/gufo/eventb-coverage#` and the reasoned modules do not.

Two transitions of `c14n:InclusiveCanonicalization`, the 2 May 2008 method, fit the fragment. `c14n:ExclusiveCanonicalization` stays the 18 July 2002 method and is not those events.

`eventb/relative-namespace/` is clause 2.1. A relative namespace URI moves the method from ready to operation failure. No event rewrites that URI to an absolute form. The phase is machine state. It is not an XML fatal error.

`eventb/omit-comments/` is clauses 2.1 and 2.3. The required form excludes comments when the comment parameter is false. The after-state is that no comment text is written. The carrier is `c14n:CanonicalOctetSequence`. The with-comments character template is a different sentence.

Four formulas are recorded because the checker rejects them. Clause 2.3 builds the representative characters of a node, including the with-comments template, and `text ≔ open+name` is not Event-B text. Clauses 2.3 and 3.6 encode those characters as UTF-8 octets, and `octet ≔ code÷64` is not Event-B text. Clause 3 of the 18 July 2002 recommendation renders a namespace when the parent is in the node-set, the namespace is visibly utilized, and either no output ancestor has rendered the prefix or the nearest output ancestor that uses it lacks that prefix and value. `unrendered∨different` and `prefix≠bound` are not Event-B text. The same clause emits an empty default declaration only when the element has no default namespace node, and `¬(default∈nodeSet)` is not Event-B text. Those sentences are not replaced by flags.

Not imported, so not machined here: the XPath node-set (`https://hiltonroscoe.com/ns/gufo/xpath10#`), the XPath node kinds and UCS text (`https://hiltonroscoe.com/ns/gufo/xpath10#data-model`), the default expression (`https://hiltonroscoe.com/ns/gufo/xpath10#expressions`), the XML 1.0 processor pipeline (`https://hiltonroscoe.com/ns/gufo/xml#`), Normalization Form C (`https://hiltonroscoe.com/ns/gufo/charmod#`, a different document from the UAX 15 citation), xml:id (`https://hiltonroscoe.com/ns/gufo/xmlid#`), xml:base (`https://hiltonroscoe.com/ns/gufo/xmlbase#`), and URI joining (`https://hiltonroscoe.com/ns/gufo/uri#`). gufo-xml1.0 already discharges the XML processor pipeline, gufo-xmlns has no Event-B model, and gufo-xpath1.0 already discharges its own machines. None of those ontologies is imported, and none of those machines is restated.

Left in the ontology: the two inputs and the absence of an exclusive cardinality between them, `c14n:rendersComments`, `c14n:RetainedNamespacePrefix`, the orphan and apex roles, the inclusive event and its disjointness from the exclusive event, the UTF-8 class, the omitted XML declaration and document type, `c14n:VisiblyUtilizedNamespace`, and `c14n:inclusivePrefix`.

Undetermined: node-set input is recommended and not required, validation is not required, ISO-8859-1 is recommended and other input encodings are optional, and a future XML version may need a modification the edition does not define.

The other leaves are the one recorded row `c14n:EventB-unaddressed`. Canonical XML 1.0 and Canonical XML 2.0 stay citations.

Camille text under `eventb/` is the source. The Rodin save is generated by `com.hiltonroscoe.gufo:gufo-harness-eventb` and is not committed. The proof is the `eventb / rodin` job.
