# Standards, definitions, interview answers and learning science: research for the lesson-quality plan

Research date: 2026-12-16. Every claim has a URL. Status labels:

- **V**: I opened this URL and the fact was on the page.
- **S**: the fact comes only from a search-result summary; I could not open the page (HTTP 403 or binary PDF). Check it before you rely on it.
- **U**: unverified. Do not use it as fact.

---

## A. Canonical sources, by section

Rule for lessons: take the definition from the primary source (column 2). Use the secondary source only to explain it.

### A.1 Engineering sections

| Section | Primary source (version) | Secondary / explainer | Status | URL |
|---|---|---|---|---|
| java | JLS + JVMS, Java SE 27 (latest, Sept 2026) | dev.java Learn (refs point to Java 27) | V | https://docs.oracle.com/javase/specs/ |
| java | JDK 25 is the current LTS (Sept 2025). Next planned LTS: Java 29 (Sept 2027) | Oracle support roadmap | S | https://www.oracle.com/java/technologies/java-se-support-roadmap.html |
| java | dev.java tutorials (official, current) | — | V | https://dev.java/learn/ |
| java / design | Oracle "OOP concepts" tutorial. It says it was written for JDK 8, so use it for concepts only | object = "software bundle of related state and behavior" | V | https://docs.oracle.com/javase/tutorial/java/concepts/index.html |
| spring | Spring Framework reference 7.1.0 (stable) | IoC/DI and "bean" definitions | V | https://docs.spring.io/spring-framework/reference/core/beans/introduction.html |
| spring | Spring Boot reference 4.2.0 (stable; 3.5.x is still listed) | — | V | https://docs.spring.io/spring-boot/index.html |
| sql | PostgreSQL docs, current = 19 (released 2026-11-19) | — | V | https://www.postgresql.org/docs/current/features.html |
| sql | ISO/IEC 9075:2023 (SQL:2023). PG meets at least 170 of 177 mandatory Core features. No DBMS claims full Core conformance | Same page | V | https://www.postgresql.org/docs/current/features.html |
| design: SOLID | R. C. Martin, SRP: "one and only one reason to change"; "This principle is about people" | — | V | https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html |
| design: LSP | Liskov & Wing, "A Behavioral Notion of Subtyping", ACM TOPLAS 16(6), 1994, DOI 10.1145/197320.197383 | Author PDF (not machine-readable) | S | https://www.cs.cmu.edu/~wing/publications/LiskovWing94.pdf |
| design: patterns | GoF book (Gamma, Helm, Johnson, Vlissides, 1994). Primary, but I could not open a publisher page | refactoring.guru: "typical solutions to commonly occurring problems in software design" | V (guru) / U (book page) | https://refactoring.guru/design-patterns/what-is-pattern |
| architecture | Fowler & Lewis: microservices = "a single application as a suite of small services, each running in its own process" | — | V | https://martinfowler.com/articles/microservices.html |
| architecture | microservices.io (Richardson): services are independently deployable and loosely coupled | — | V | https://microservices.io/patterns/microservices.html |
| architecture | Kleppmann & Riccomini, DDIA **2nd ed.** (O'Reilly, March 2026) | — | V | https://martin.kleppmann.com/2026/03/24/designing-data-intensive-applications-2e.html |
| architecture | AWS Well-Architected Framework (last updated 2026-11-16) | — | V | https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html |
| security | OWASP ASVS **5.0.0** (30 May 2025) | — | V | https://asvs.owasp.org/ |
| security | OWASP Top 10 **2025** (A01 Broken Access Control … A10 Mishandling of Exceptional Conditions) | — | V | https://top10.owasp.org/2025 |
| security | NIST SP 800-63B-4: 15+ chars for single-factor passwords, no composition rules, no forced periodic change | — | V | https://pages.nist.gov/800-63-4/sp800-63b.html |
| security | SP 800-63-4 final: July 2025 (CSRC history: 07/31/25) | — | S | https://csrc.nist.gov/pubs/sp/800/63/4/final |
| security | RFC 9110 HTTP Semantics (June 2022, STD 97) | — | V | https://www.rfc-editor.org/rfc/rfc9110.html |
| security | RFC 9700 OAuth 2.0 Security BCP (Jan 2025, BCP 240; updates RFC 6749/6750/6819) | — | V | https://www.rfc-editor.org/rfc/rfc9700.html |
| security / banking | PCI DSS **v4.0.1** (11 June 2024). Limited revision with no new requirements. v4.0 retired 31 Dec 2024 | — | V | https://blog.pcisecuritystandards.org/just-published-pci-dss-v4-0-1 |
| containers | OCI specs: runtime-spec, image-spec, distribution-spec | — | V | https://opencontainers.org/about/overview/ |
| kubernetes | kubernetes.io: "a portable, extensible, open source platform for managing containerized workloads and services…" | — | V | https://kubernetes.io/docs/concepts/overview/ |
| kubernetes | Latest 1.37.4 (2026-12-08). Maintained: 1.37, 1.36, 1.35 | — | V | https://kubernetes.io/releases/ |
| ci-cd | Fowler, "Continuous Integration" (rev. 18 Jan 2024) | — | V | https://martinfowler.com/articles/continuousIntegration.html |
| ci-cd | DORA: **five** metrics now (lead time, deploy frequency, failed deployment recovery time, change fail rate, deployment rework rate) | — | V | https://dora.dev/guides/dora-metrics/ |
| gitops | OpenGitOps v1.0.0: Declarative; Versioned and Immutable; Pulled Automatically; Continuously Reconciled | — | V | https://opengitops.dev/ |
| iac | HashiCorp: Terraform is "an infrastructure as code tool…" (vendor; no neutral standard found) | — | V | https://developer.hashicorp.com/terraform/intro |
| platform | CNCF Platforms white paper: a platform is "an integrated collection of capabilities defined and presented according to the needs of the platform's users" | — | V | https://tag-app-delivery.cncf.io/whitepapers/platforms/ |

### A.2 Process, domain, language and docs sections

| Section | Primary source (version) | Key fact | Status | URL |
|---|---|---|---|---|
| process | Scrum Guide **2020** (Nov 2020) | "a lightweight framework that helps people, teams and organizations generate value through adaptive solutions for complex problems" | V | https://scrumguides.org/scrum-guide.html |
| process | Agile Manifesto (2001) | 4 values ("Individuals and interactions over processes and tools", …) | V | https://agilemanifesto.org/ |
| banking (CB) | Bakong official site (NBC) | P2P transfers by QR or phone number. Under NBC supervision. 61 members listed | V | https://bakong.nbc.gov.kh/en/ |
| banking (CB) | KHQR | "a standardization of QR Code (EMV)". One code accepts many providers | V | https://bakong.nbc.gov.kh/en/ |
| banking | ISO 20022 "Universal financial industry message scheme" | Methodology + repository (data dictionary, message catalogue) | S | https://www.iso20022.org/about-iso-20022 |
| english | CEFR, Council of Europe (Companion Volume 2020 is the current descriptor set) | B1/B2 global descriptors | S (coe.int returned 403) | https://www.coe.int/en/web/common-european-framework-reference-languages/table-1-cefr-3.3-common-reference-levels-global-scale |
| docs / all | ISO 24495-1:2023 Plain language | 4 principles: relevant, findable, understandable, usable | S | https://www.iso.org/standard/78907.html |
| docs / all | Diátaxis: tutorial, how-to, reference, explanation | 2 axes: action/cognition × acquisition/application | V | https://diataxis.fr/start-here/ |
| docs / all | Microsoft Writing Style Guide, global English (updated 2026-10-15) | See section E | V | https://learn.microsoft.com/en-us/style-guide/global-communications/writing-tips |
| frontend | MDN / WHATWG (not checked in this pass) | — | U | https://developer.mozilla.org/ |
| career, communication, leadership, business, craft | No single standard body. Use the hiring company's own pages (section C) and named books, and mark them as opinion | — | — | https://www.aboutamazon.com/news/workplace/amazon-interview-best-tips |

**Version traps to fix in lessons.** Each one is a common mistake. The row shows what the source says now.

| Old belief | Current fact | URL |
|---|---|---|
| "4 DORA metrics" | 5 metrics (deployment rework rate added). MTTR is now "failed deployment recovery time" | https://dora.dev/guides/dora-metrics/ |
| Top 10 2021 | Top 10 2025 (new A03 Software Supply Chain Failures, A10 Mishandling of Exceptional Conditions) | https://top10.owasp.org/2025 |
| ASVS 4.0.3 | ASVS 5.0.0 | https://asvs.owasp.org/ |
| "Passwords need symbols and must expire" | 800-63B-4: no composition rules, no periodic change | https://pages.nist.gov/800-63-4/sp800-63b.html |
| Java 21 is the newest LTS | Java 25 is the LTS. Java 27 is the latest release | https://docs.oracle.com/javase/specs/ |
| Spring Boot 3 / Framework 6 | Boot 4.2 / Framework 7.1 are stable | https://docs.spring.io/spring-boot/index.html |
| DDIA 1st ed. (2017) | 2nd ed. 2026 | https://martin.kleppmann.com/2026/03/24/designing-data-intensive-applications-2e.html |
| PCI DSS v4.0 | v4.0.1 is the only active version | https://blog.pcisecuritystandards.org/just-published-pci-dss-v4-0-1 |

---

## B. Standard definition format

### B.1 What the standards say

| Rule | Source | Status | URL |
|---|---|---|---|
| "The definition shall be written in such a form that it can replace the term in its context" (substitution) | ISO/IEC Directives Part 2 (2021), 16.5.6 | V (text extracted from PDF) | https://www.cta.tech/media/1ebl2xah/iso-iec-directives-part-2.pdf |
| Does not start with "the"/"a" and does not end with a full stop. A definition must not contain a requirement | same, 16.5.6 | V | https://www.cta.tech/media/1ebl2xah/iso-iec-directives-part-2.pdf |
| One definition per entry. If one term has two concepts, make two entries with a `<domain>` label (e.g. `die <extrusion>`, `die <moulding>`) | same, 16.5.6 | V | https://www.cta.tech/media/1ebl2xah/iso-iec-directives-part-2.pdf |
| "Circular definitions, which repeat the term being defined, are not allowed" | same, 16.5.6 | V | https://www.cta.tech/media/1ebl2xah/iso-iec-directives-part-2.pdf |
| Examples illustrate. They are statements of fact with no "shall/should/may" | same, 16.5.7 | V | https://www.cta.tech/media/1ebl2xah/iso-iec-directives-part-2.pdf |
| Genus–differentia (intensional) definition: genus = the broader family; differentia = what sets this concept apart | Wikipedia (secondary). ISO 704:2022 is primary but paywalled | V (secondary) | https://en.wikipedia.org/wiki/Genus%E2%80%93differentia_definition |
| ISO 704 has clauses on intensional definitions and a "principle of substitution" (2022 = 4th edition) | ISO 704 table of contents, from search only | S | https://www.iso.org/standard/79077.html |
| Use one word for one concept, consistently. Avoid synonyms | Microsoft Style Guide | V | https://learn.microsoft.com/en-us/style-guide/global-communications/writing-tips |

### B.2 Template for lesson glossaries

```
**<term>** (<domain>, if the term has more than one meaning)
<category: the nearest broader concept> that <distinguishing feature(s)>[, so that <purpose>]
Source: <primary source + version + URL>
Example: <one concrete statement of fact>
Not to be confused with: <near term> — <one-line difference>
```

Checks before you publish a definition:
1. **Substitution test.** Replace the term in a real sentence with the definition. The sentence must still read correctly.
2. **No circularity.** The definition must not use the term itself or one of its derived forms.
3. **The category is one level up.** For example, "a bean is an *object* that…", not "a bean is a *thing* that…".
4. **Keep the "so that" purpose clause separate.** In ISO form the definition has no purpose clause. In lessons the purpose helps learning, so keep it, but put it after a comma.
5. **Match the primary source's meaning.** Quote the source if you paraphrase it.

Worked example (from the Spring reference): **bean** — object that is instantiated, assembled and managed by a Spring IoC container, so that the container controls its creation and dependencies. https://docs.spring.io/spring-framework/reference/core/beans/introduction.html

---

## C. Interview answer standards

### C.1 Behavioural answers

| Structure | What it is | Evidence / source | Status | URL |
|---|---|---|---|---|
| STAR | Situation, Task, Action, Result. Amazon uses it in its behavioural interviews: "not something to memorize but rather a tool". Say "I", not "we". Give metrics. Use recent examples | Amazon (hiring company) | V | https://www.aboutamazon.com/news/workplace/amazon-interview-best-tips |
| STAR + Leadership Principles | Prepare stories for each Amazon Leadership Principle | Amazon | S | https://www.aboutamazon.com/news/workplace/amazon-leadership-principles-interview |
| CARL | Context (= Situation + Task), Action, Result, Learning. University careers services use it alongside STAR | Universities (WSU, Warwick) | S | https://warwick.ac.uk/services/careers/blog/shine_like_a_star_in_your_applications |

No controlled study shows that STAR is better than other structures. Its authority comes from employers who say they use it. Treat it as an **industry convention**, not a research finding.

### C.2 Technical concept answers

No hiring company publishes a formal template. The template below combines what official sources do say:
- Meta values how you solve a problem and asks you to "talk about your solution" and "explore the inherent tradeoffs". https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta/
- Diátaxis "explanation" covers context, alternatives and trade-offs. https://diataxis.fr/explanation/

Template (call it DWET):
1. **Definition**: one sentence in the B.2 format, from the primary source.
2. **Why it exists**: the problem it solves.
3. **Example**: a concrete case, if possible from banking or your own project.
4. **Trade-off**: when not to use it, its cost, or an alternative.
5. (Optional) **Experience**: "In my project I…" (one line).

### C.3 System design interview

| Step | Guidance | Source | URL |
|---|---|---|---|
| 1. Understand the problem, set the scope (3–10 min) | Ask about requirements, scale, latency, storage | Alex Xu, ByteByteGo; Meta: "Start with requirements" | https://bytebytego.com/courses/system-design-interview/a-framework-for-system-design-interviews |
| 2. High-level design, get buy-in (10–15 min) | Draw the main components and agree with the interviewer | ByteByteGo | https://bytebytego.com/courses/system-design-interview/a-framework-for-system-design-interviews |
| 3. Deep dive (10–25 min) | Focus on the "interesting, hard problems". Discuss trade-offs | ByteByteGo; Meta | https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta/ |
| 4. Wrap up (3–5 min) | Name the bottlenecks, failure cases and next steps | ByteByteGo | https://bytebytego.com/courses/system-design-interview/a-framework-for-system-design-interviews |
| Throughout | "Make it a conversation… but make sure you drive towards a good solution" | Meta (2022 post, may be dated) | https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta/ |

### C.4 Live coding: think aloud

| Practice | Source | Status | URL |
|---|---|---|---|
| Solve out loud: "the way you solve problems… can be as important as having the right answer" | Meta | V | https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta/ |
| Don't jump to brute force. Ask when stuck. Find your own bugs | Meta | V | https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta/ |
| Think out loud and confirm assumptions (Google "How we hire") | Third-party quote of Google's page | S | https://students.googleblog.com/2015/07/google-interns-top-5-interview-tips.html |

Suggested order (synthesis of the rows above): restate the problem → clarify inputs and edge cases → state your approach and its complexity → code while you narrate → test with examples → discuss improvements.

---

## D. Learning science

### D.1 Evidence table

Dunlosky ratings: Dunlosky, Rawson, Marsh, Nathan & Willingham (2013), *Psychological Science in the Public Interest* 14(1), 4–58, DOI 10.1177/1529100612453266. Ratings taken from the authors' AFT summary.

| Technique | Meaning | Evidence strength | How a lesson applies it | URL |
|---|---|---|---|---|
| Retrieval practice (practice testing) | Recall from memory instead of rereading | **High** (Dunlosky). Roediger & Karpicke 2006: testing beat restudy at 2 days and 1 week; restudy won only at 5 min | End every page with 3–5 recall questions, answers hidden. Open the page with "what do you remember from the last lesson?" | https://www.aft.org/ae/fall2013/dunlosky |
| Spacing (distributed practice) | Spread reviews over time | **High** (Dunlosky). Cepeda et al. 2006 meta-analysis (839 assessments): the best gap grows with the retention interval | Put review cards in an FSRS deck. Link back to earlier lessons after 1 day, 1 week and 1 month | https://pubmed.ncbi.nlm.nih.gov/16719566/ |
| Interleaving | Mix problem types in one session | **Moderate** (Dunlosky). EEF 2021: almost all studies are in maths | Mixed quizzes across sections (e.g. "is this SRP, OCP or LSP?"), not drills on a single topic | https://www.aft.org/ae/fall2013/dunlosky |
| Elaborative interrogation | Ask "why/how is this true?" and answer it | **Moderate** (Dunlosky) | Add a "Why?" prompt after key facts. The learner checks the answer against the source | https://www.learningscientists.org/blog/2016/7/7-1 |
| Self-explanation | Explain each step or idea to yourself | **Moderate** (Dunlosky). Bisra et al. 2018 meta-analysis: g = 0.55 (64 studies, ~6,000 participants) | "Explain this code line by line in your own words" prompts | https://www.bps.org.uk/research-digest/self-explanation-powerful-learning-technique-according-meta-analysis-64-studies |
| Worked examples (CLT) | Study a fully solved example before solving alone | Strong within cognitive load theory: "the best known and most widely studied" CLT effect. **Expertise reversal**: the benefit fades as learners gain knowledge | Show a solved example, then a faded one (steps removed), then a problem to solve alone | https://en.wikipedia.org/wiki/Worked-example_effect |
| Dual coding / multimedia | Words + graphics together | Mayer: multimedia principle, median d = 1.35 (13 tests). Spatial contiguity d = 0.82, coherence d = 0.86, signaling d = 0.70. Redundancy: no benefit from on-screen text added to narration (d = 0.10) | One SVG diagram per concept, labels placed next to the parts, no decorative images | https://www.unh.edu/teaching-learning-resource-hub/sites/default/files/media/2023-06/itow-research-based-principles-for-designing-multimedia-instruction-mayer.pdf |
| Segmenting / pre-training | Short learner-paced parts; key terms before the lesson | Mayer: segmenting d = 0.67, pre-training d = 0.78 | Short sections. A "key terms" box at the top of the page | (same Mayer PDF as above) |
| Concrete examples | Tie abstract ideas to specific cases | One of the Learning Scientists' six strategies. Not rated by Dunlosky | 2+ different examples per concept (one banking example, one generic) | https://www.learningscientists.org/downloadable-materials |
| Rereading, highlighting, summarising | — | **Low** (Dunlosky) | Do not build lessons around "read again" or "summary" as the main activity | https://www.aft.org/ae/fall2013/dunlosky |
| FSRS (spaced-repetition scheduler) | Models Difficulty, Stability, Retrievability. You set a desired retention (70–97% is reasonable) | The project's own claim: 20–30% fewer reviews than SM-2 for the same retention, based on old simulations. Not independently verified | Export a review deck per lesson. Use FSRS in Anki | https://github.com/open-spaced-repetition/awesome-fsrs/wiki/ABC-of-FSRS |

Caution from the EEF (2021): these approaches "can have a meaningful impact", but evidence from real classrooms is limited. Retrieval practice evidence beyond facts and vocabulary is uncertain. Status **S**; the EEF page returned 403. https://educationendowmentfoundation.org.uk/news/new-what-do-we-really-know-about-cognitive-science-in-the-classroom-eef-publishes-new-review-of-the-evidence/

### D.2 Lesson-page skeleton (derived from D.1)

1. Key terms box (pre-training, definitions in B.2 format)
2. Explanation in short segments, with one diagram placed next to its text
3. Worked example, then a faded example
4. "Why?" prompts and a self-explanation prompt
5. Interview answer (DWET or STAR)
6. Retrieval quiz (mixed with earlier topics) and FSRS cards

---

## E. Plain language for ESL readers

| Guideline | Source | Status | URL |
|---|---|---|---|
| Four principles: relevant (readers get what they need), findable, understandable, usable. Applies to text documents. English examples only | ISO 24495-1:2023 | S | https://www.iso.org/standard/78907.html |
| ISO 24495-1 deliberately does not use readability formulas | Canada Our Languages blog | S | https://nos-langues.canada.ca/en/blogue-blog/readability-formulas-eng |
| Write for a specific audience (Plain Writing Act 2010). The old plainlanguage.gov content now lives on digital.gov | digital.gov | V | https://digital.gov/guides/plain-language/ |
| Use active voice, present tense, no hidden verbs ("decide", not "make a decision") | digital.gov writing guide | V | https://digital.gov/guides/plain-language/writing/ |
| Short, simple sentences. Turn complex sentences into lists and tables. Keep "that"/"who" and articles. No idioms or culture-specific references. No modifier stacks. Link at most 2–3 clauses. One word per concept. Common abbreviations only. Watch "-ing" and "-ed" words | Microsoft Style Guide, global communications | V | https://learn.microsoft.com/en-us/style-guide/global-communications/writing-tips |
| B2 readers can understand the main ideas of complex text, including technical discussion in their field. B1: main points of clear standard input on familiar matters | CEFR global scale | S (403; wording from search snippet) | https://www.coe.int/en/web/common-european-framework-reference-languages/table-1-cefr-3.3-common-reference-levels-global-scale |
| Readability formulas (e.g. Flesch-Kincaid) only flag hard text. They ignore the reader, they misread lists, and lowering the score did not improve comprehension. Test with real readers | AHRQ | S | https://www.ahrq.gov/talkingquality/resources/writing/tip6.html |

Target for these lessons: **B2 for technical prose** (the reader's own field), **B1 for instructions and glossary lines**. Use a readability score only as a warning sign, never as a pass/fail gate.

---

## F. Cambodia banking interview context

| Fact | Status | URL |
|---|---|---|
| Bakong is a payment system and P2P transfer service. You send by QR code or phone number, not by account number. It uses blockchain and is supervised by the NBC | V | https://bakong.nbc.gov.kh/en/ |
| KHQR is "a standardization of QR Code (EMV)". One KHQR code accepts payments from many providers. The site offers KHQR guidelines and an SDK | V | https://bakong.nbc.gov.kh/en/ |
| 61 member institutions are listed (my count; the site gives no total) | V (count is mine) | https://bakong.nbc.gov.kh/en/ |
| Official launch 28 Oct 2020 (press, not NBC) | V (press) | https://www.thestar.com.my/aseanplus/aseanplus-news/2020/10/28/cambodia039s-central-bank-launches-mobile-payment-platform |
| An NBC official said "Bakong is not a CBDC" (other outlets call it a quasi-CBDC; the label is disputed) | S | https://en.vietstock.vn/2020/11/nbcs-serey-bakong-not-a-cbdc-979-427782.htm |
| NBC issued the "Technology and Cyber Risk Management Guidelines for Banks and Financial Institutions" (TCRMG). They replace the 2019 Technology Risk Management Guidelines. AKP (state news agency), 21 May 2026, says "earlier this year" | V (AKP page) | https://akp.gov.kh/post/detail/370950 |
| TCRMG year: Thales calls it a "2025 release"; AKP implies 2026. Conflicting. Prakas number and effective date not found | **U** | https://cpl.thalesgroup.com/compliance/apac/complying-with-the-tcrmg-in-cambodia |
| 2019 TRM Guidelines (July 2019) PDF on nbc.gov.kh; nbc.gov.kh itself returned 403 to me | S | https://data.opendevelopmentmekong.net/th/library_record/technology-risk-management-guidelines |

Not verified, so do not state them as fact in lessons: Bakong transaction volumes, the KHQR spec version, whether NBC mandates ISO 20022, and the TCRMG's exact requirements.

---

## Fetch failures (so the next pass can retry)

These returned 403 or unreadable binaries:
- iso.org, coe.int, nbc.gov.kh, sagepub (Dunlosky), Springer (Sweller 2019), EEF, the ISO 704 previews, openjdk.org, the oracle.com roadmap, iso20022.org pages.

Facts from these are marked **S** above.
