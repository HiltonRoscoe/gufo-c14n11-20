# Clause map

Canonical XML Version 1.1, W3C Recommendation 2 May 2008, and Exclusive XML Canonicalization Version 1.0, W3C Recommendation 18 July 2002. No corrigendum or erratum is in force for either recommendation. Canonical XML 2.0 is a Candidate Recommendation of 24 January 2012. It is recorded and not axiomatized.

Pinned copies:

- `references/REC-xml-c14n11-20080502.html`. Ten heading end tags in the W3C file were split across a newline. Those ten tags were rejoined. The wording is unchanged.
- `references/REC-xml-exc-c14n-20020718.html`. The W3C file is ISO-8859-1. The pin is the same text encoded as UTF-8.

Canonical XML 1.0 (15 March 2001) is not pinned. Its section ids collide with the 1.1 text, and `ontology/provisions.tsv` keys rows only by section id. Canonical XML 2.0 HTML is not pinned.

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine |
| markup | Import | The spine |
| XPath 1.0 data model, 16 November 1999 | Import | `ontology/canonicalization.ttl` imports `xpath10#data-model` |
| XPath expression, location, and function modules | Not imported | The expression class on the spine is used. Those modules are not |
| XML 1.0 Fourth Edition, 16 August 2006 | Citation | `ontology/citations.ttl`. gUFO-XML models the Fifth Edition, 26 November 2008 |
| XML 1.0 Second Edition, October 2000 | Citation | `ontology/citations.ttl`. Same modeled edition |
| Namespaces in XML 1.0 (Second Edition) | Citation | `ontology/citations.ttl`. gUFO-XMLNS models the Third Edition, 8 December 2009 |
| Namespaces in XML, January 1999 | Citation | `ontology/citations.ttl`. Same modeled edition |
| Canonical XML 1.0, 15 March 2001 | Citation, not axiomatized | `ontology/citations.ttl` |
| Canonical XML 2.0, 24 January 2012 | Recorded, not axiomatized | `ontology/citations.ttl` |
| xml:id 1.0, 9 September 2005 | Citation | `ontology/citations.ttl` |
| XML Base, 27 June 2001 | Citation | `ontology/citations.ttl` |
| xml1:Document | Alignment, not a subclass | `ontology/alignment.ttl` |

Queue edges to XML 1.0, Namespaces, and XPath 1.0 are board dependencies. Only the XPath subset is an `owl:imports`.

| Phase | Module | What it holds |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. No domain class |
| P2 | `ontology/canonicalization.ttl` | The event, the octet sequence, the XPath subset |

Canonicalization is an event. The inclusive method of 2 May 2008 and the exclusive method of 18 July 2002 are disjoint events under it. The exclusive method is the 15 March 2001 serialization with exceptions. It does not copy ancestor `xml:lang` or `xml:space`. It is not a subclass of the inclusive event.

The octet sequence is an abstract individual. It is not a subclass of `xml1:Document`, of `xpath:NodeSet`, or of `xpath:StringValue`. An apex and an orphan are roles of `xpath:ElementNode`. A visibly utilized namespace is a role of `xpath:NamespaceNode`. The inclusive prefix list is a datatype on the exclusive event. The element that spells the list is not that parameter.

Every extractor leaf is `recorded`. The rationales name the class and the character-level, Unicode, or URI procedure OWL 2 DL does not state. The foundational gate loads only the spine, so an `encoded` status would not resolve. The exclusive section 3 opening is its own leaf: it states the normative method and the extractor treats it as a parent.

Leaf ids are the extractor ids. Shared ids (`abstract`, `status-of-this-document`, `table-of-contents`, `1-1-terminology`, `1-3-limitations`) are one clause. Section 2.2's id is `DefaultExpression`, section 3.4's id is `elem4`, and section 3.5's id is the example id, including its spaces.
