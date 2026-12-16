# Audit: security, containers, kubernetes, ci-cd, gitops, iac, platform

Date: 2026-12-16 · Repo: `mengty-learns-main` · Read-only audit, no files changed.
Scope: 65 content pages (the 7 `index.mdx` stubs are excluded). Rules from `CONTENT-PLAN.md` §1.
Earlier audits checked: `docs/audit/CONTENT-AUDIT.md`, `CONTENT-AUDIT-2.md`, `content-backlog*.csv`.

**Deep-read (10):** `security/oauth21-oidc-pkce`, `sessions-vs-jwt`, `passwords`, `owasp-top-10`,
`secrets-management`, `csrf-ssrf`, `compliance-pci-gdpr-soc2`, `kubernetes/pods-deployments`, `probes`,
`ci-cd/pipeline-anatomy`. I also read most of `configmaps-secrets`, `requests-limits-oom`, `kubectl-apply`,
`service-routing`, `image-layers-cache`, `docker-basics`, `deploy-and-rollback`, `what-is-gitops`,
`remote-state-locking`, `vault-secrets`, `devsecops-pipeline`, `oidc-not-keys` and `asvs-5-overview`.
**Quick pass (TL;DR, frontmatter, metrics, grep checks):** all other pages. Their scores are less certain.

Scale: 1 = poor, 3 = acceptable, 5 = excellent.
Columns: M = Meaning, C = Clarity, I = Interview, P = Practice, X = Correctness.

## Measured facts (whole scope)

| Metric | Value |
|---|---|
| Pages with any "interview" content | **0 / 65** |
| Quiz questions per page | 2 on 64 pages, 3 on 1 page (`keycloak-realms-clients-roles`) |
| Pages with a runnable `<LabLink>` | 7 (the 3 cheatsheets, `service-routing`, `image-layers-cache`, `multi-stage-nextjs`, `first-project`) |
| Code blocks in Java / Spring | **0** (security: 10 `ts` and 1 `tsx`) |
| Links into `spring/`, `java/`, `banking/`, `career/` | **0** (checked `related` and body) |
| Sentences over 25 words (rough script) | about 31–36% per section (rule: ≤ 25 words) |
| Pages with no TL;DR | `service-routing`, `devsecops-pipeline`, `secure-deployment-platform`, `vault-secrets` |
| `description` over 160 chars | `compliance-pci-gdpr-soc2` 178, `internal-vs-external-apis` 166, `devsecops-pipeline` 175, `nginx-edge` 161, `security-baseline` 172, `vault-secrets` 166, `vpn-private-access` 178 |

Interview material exists, but in other sections: `career/devops-sre-interview.mdx` and
`career/security-engineer-interview.mdx`. None of the 65 pages links to them.

---

## (a) Score table

### Security (19)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| asvs-5-overview (17 chapters and L1–L3 correct) | 5 | 3 | 2 | 2 | 5 |
| authn-vs-authz (BOLA covered; quick pass) | 4 | 3 | 2 | 2 | 4 |
| compliance-pci-gdpr-soc2 (thin PCI; "hash of PII" claim) | 3 | 3 | 2 | 2 | 3 |
| csrf-ssrf (critical fixed; small IPv6 gaps left) | 4 | 3 | 2 | 2 | 4 |
| file-uploads (quick pass) | 4 | 3 | 2 | 2 | 4 |
| internal-vs-external-apis (mTLS named, not explained) | 4 | 3 | 2 | 2 | 4 |
| keycloak-realms-clients-roles (quick pass) | 4 | 3 | 2 | 2 | 4 |
| oauth21-oidc-pkce (no OAuth roles; PKCE overstated; `Buffer`) | 3 | 3 | 2 | 2 | 3 |
| owasp-top-10 (2025 list matches; very thin) | 4 | 4 | 2 | 2 | 5 |
| passwords (no PCI DSS conflict; no Java) | 4 | 3 | 2 | 2 | 4 |
| rate-limiting (wrong RFC for 429) | 4 | 3 | 2 | 2 | 4 |
| secrets-management (stale `out/`; no rotation steps) | 3 | 4 | 2 | 2 | 3 |
| security-headers (quiz still says "Pages") | 4 | 3 | 2 | 2 | 4 |
| sessions-vs-jwt (good RFC 8725 coverage) | 4 | 3 | 2 | 2 | 4 |
| sql-injection (good; TypeScript only) | 5 | 4 | 2 | 2 | 5 |
| sso-architecture-keycloak (quick pass) | 4 | 3 | 2 | 2 | 4 |
| supply-chain (repo table now right; no real incidents) | 4 | 3 | 2 | 2 | 4 |
| threat-modeling (stale "CDN/Pages" architecture) | 4 | 4 | 2 | 2 | 3 |
| xss-csp (no SSR DOMPurify note) | 4 | 3 | 2 | 2 | 4 |

### Containers (9)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| compose (adminer fix done) | 4 | 3 | 2 | 2 | 4 |
| docker-basics (no namespaces/cgroups/OCI in the body) | 3 | 4 | 2 | 2 | 4 |
| docker-cheatsheet | 4 | 4 | 2 | 3 | 4 |
| docker-networking | 4 | 3 | 2 | 2 | 4 |
| dockerfile-best-practices (`alpine3.21`: check if EOL) | 4 | 3 | 2 | 3 | 4 |
| image-layers-cache (no OCI/overlay definition; no lockfile) | 3 | 4 | 2 | 3 | 3 |
| multi-stage-nextjs (lab uses `npm install` with no lockfile) | 4 | 3 | 2 | 4 | 3 |
| non-root-and-scanning (says lab uses `USER nextjs`; it now uses `1001:1001`) | 4 | 3 | 2 | 3 | 3 |
| volumes-vs-bind-mounts | 4 | 4 | 2 | 2 | 4 |

### Kubernetes (8)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| configmaps-secrets (good base64 vs encryption point) | 4 | 3 | 2 | 2 | 4 |
| helm-basics (`ingress-nginx` as the example chart) | 4 | 3 | 2 | 2 | 4 |
| kubectl-apply (critical Flow fixed) | 4 | 3 | 2 | 2 | 4 |
| kubectl-cheatsheet (has CrashLoop/Pending cards) | 4 | 4 | 3 | 3 | 4 |
| pods-deployments (selector "edit" wording; v1.34.1 in prose) | 4 | 4 | 2 | 2 | 3 |
| probes (best page in scope; no Spring Actuator) | 5 | 4 | 3 | 2 | 4 |
| requests-limits-oom (QoS eviction order too simple) | 4 | 3 | 3 | 2 | 4 |
| service-routing (retired `ingress-nginx`; kube-proxy modes wrong) | 4 | 3 | 2 | 4 | 3 |

### CI/CD (6)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| caching (no "When you DON'T need this") | 4 | 3 | 2 | 2 | 4 |
| deploy-and-rollback (says deploy is "planned, not live") | 4 | 4 | 3 | 2 | 3 |
| github-actions (critical fixed) | 4 | 4 | 2 | 2 | 4 |
| oidc-not-keys (trust policies correct; "planned" is stale) | 5 | 3 | 2 | 2 | 4 |
| pipeline-anatomy ("real ci.yml" is wrong; CI/CD not defined) | 3 | 4 | 2 | 2 | 2 |
| this-site-pipeline (says 3 workflows; repo has 5) | 3 | 4 | 1 | 3 | 2 |

### GitOps (3)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| argocd-vs-flux | 4 | 3 | 3 | 2 | 4 |
| drift-reconciliation | 4 | 3 | 2 | 2 | 4 |
| what-is-gitops (OpenGitOps principles paraphrased as "Git" and "in-cluster") | 3 | 4 | 2 | 2 | 4 |

### IaC (6)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| first-project (real local lab) | 4 | 4 | 2 | 4 | 4 |
| modules | 4 | 3 | 2 | 2 | 4 |
| plan-apply (`tofu` never run locally) | 4 | 3 | 2 | 2 | 4 |
| remote-state-locking (both criticals fixed) | 4 | 3 | 2 | 2 | 4 |
| terraform-vs-opentofu | 4 | 3 | 3 | 1 | 4 |
| tofu-cheatsheet (all commands "not run") | 4 | 4 | 2 | 2 | 4 |

### Platform (11)

| Page (note) | M | C | I | P | X |
|---|---|---|---|---|---|
| ansible-essentials | 4 | 3 | 2 | 2 | 4 |
| api-gateway-kong-gravitee | 4 | 3 | 3 | 2 | 4 |
| devsecops-pipeline (no TL;DR; no DAST stage) | 4 | 3 | 2 | 2 | 4 |
| elk-logging | 4 | 3 | 2 | 2 | 4 |
| nginx-edge | 4 | 3 | 2 | 2 | 4 |
| prometheus-grafana | 4 | 3 | 2 | 2 | 4 |
| secure-deployment-platform (no TL;DR) | 4 | 3 | 3 | 2 | 4 |
| security-baseline | 4 | 3 | 2 | 2 | 4 |
| slo-and-runbooks | 4 | 3 | 3 | 2 | 4 |
| vault-secrets (no TL;DR; good on leases and unseal) | 4 | 3 | 2 | 2 | 4 |
| vpn-private-access | 4 | 3 | 2 | 2 | 4 |

### Section averages

| Section | M | C | I | P | X |
|---|---|---|---|---|---|
| Security (19) | 3.9 | 3.2 | 2.0 | 2.0 | 3.9 |
| Containers (9) | 3.8 | 3.4 | 2.0 | 2.7 | 3.7 |
| Kubernetes (8) | 4.1 | 3.4 | 2.4 | 2.4 | 3.8 |
| CI/CD (6) | 3.8 | 3.7 | 2.0 | 2.2 | 3.2 |
| GitOps (3) | 3.7 | 3.3 | 2.3 | 2.0 | 4.0 |
| IaC (6) | 4.0 | 3.3 | 2.2 | 2.2 | 4.0 |
| Platform (11) | 4.0 | 3.0 | 2.3 | 2.0 | 4.0 |

---

## (b) Top 15 findings

| # | Where | Problem | Pri | Fix |
|---|---|---|---|---|
| 1 | `ci-cd/pipeline-anatomy.mdx:98-122` | Says "Here is the real `.github/workflows/ci.yml`", then shows unpinned `@v4` actions and no `permissions:`. The real file pins every action to a SHA and sets `contents: read`. The page teaches the insecure pattern that `supply-chain` and `github-actions` warn against. | High | Paste the real file, or generate the snippet from it in CI so it cannot drift. |
| 2 | `kubernetes/service-routing.mdx:223`, `helm-basics.mdx:39`, `labs/k8s-service-routing/README.md:14` | Recommends `ingress-nginx`. Kubernetes retired it in March 2026: no more releases or security fixes. A bank interviewer will expect you to know this. | High | Add a Gotcha about the retirement and Gateway API. Change the lab to a Gateway API controller, or mark it legacy. |
| 3 | `kubernetes/service-routing.mdx:69` | "kube-proxy (via iptables/IPVS/eBPF)". kube-proxy modes are iptables and nftables. IPVS was deprecated in v1.35. eBPF means a CNI such as Cilium *replacing* kube-proxy. Card at `:17` also says EndpointSlices "only include" Ready Pods; in fact they list all endpoints with `conditions.ready`. | High | Rewrite as "kube-proxy (iptables or nftables; IPVS deprecated in 1.35) or a kube-proxy replacement (Cilium eBPF)". Change "only includes" to "marks ready". |
| 4 | `security/oauth21-oidc-pkce.mdx:15,37,66` | OAuth is never defined, and the four roles from RFC 6749 §1.1 are missing. "PKCE required for all clients" is stronger than the draft and RFC 9700, which allow a confidential client to use the OIDC `nonce` instead. Client Credentials (machine-to-machine), DPoP/mTLS-bound tokens and FAPI 2.0 (open banking) are also missing. | High | Add a 2-line definition, a roles table, an RFC 9700 source, and a "Banking: FAPI 2.0" note. *Exact draft wording not re-checked.* |
| 5 | `security/passwords.mdx:12,66,73` | Teaches NIST rules only. For a bank, PCI DSS v4.0.1 conflicts with them. Req 8.3.6: at least 12 chars, letters and digits. Req 8.3.9: change every 90 days if the password is the only factor. Req 8.3.4: lock out after 10 or fewer tries, for at least 30 minutes. `tested_with` says "SP 800-63B", not Rev 4. No Spring Security `Argon2PasswordEncoder`. | High | Add a "NIST vs PCI DSS" table and the Java encoder snippet. Change the label to "SP 800-63B-4". *PCI numbers from memory: check them in the PCI document.* |
| 6 | `security/compliance-pci-gdpr-soc2.mdx:16,58,77,94` | Says that logging a "payload hash" of PII keeps audit logs out of GDPR erasure. An unkeyed hash of low-entropy PII (phone, email) can be reversed, so it is still personal data. There are no core PCI terms either: CDE, CHD vs SAD (never store CVV after authorisation), Req 3.5 (render PAN unreadable), 3.6/3.7 (key management), 4.2 (TLS), 8.4.2 (MFA into the CDE), 10 (logging). | High | Change to "subject ID + keyed HMAC, or no PII". Add a short PCI DSS v4.0.1 requirements table. |
| 7 | `containers/non-root-and-scanning.mdx:77,80` | Old CNT-108 drift, now reversed. The page says the lab "uses `USER nextjs`", but `labs/docker-multistage-next/Dockerfile:24` now has `USER 1001:1001`. | Med | Say the lab already uses a numeric UID. |
| 8 | `ci-cd/this-site-pipeline.mdx:3,14,32`; `deploy-and-rollback.mdx:12,71,100`; `oidc-not-keys.mdx:119`; `secrets-management.mdx:43`; `threat-modeling.mdx:43`; `security-headers.mdx:89` | Repo drift. These pages say there are "three workflows" (there are 5), that the Workers deploy is "planned, not live" (`deploy.yml` deploys on `vX.Y.Z` tags), "static export `out/`" (the config is `output: 'standalone'`), and "CDN/Pages". `wrangler "3.99+"` is out of date (current major is 4, not re-checked). | Med | One sweep to fix these. Then add a CI grep that fails on `out/`, `not live`, `Pages` in `content/docs`. |
| 9 | `containers/image-layers-cache.mdx:41,56-66`, `labs/docker-multistage-next/Dockerfile:7-8` | Teaches `COPY package.json` + `npm install` with no lockfile. That build is not reproducible, and it contradicts `dockerfile-best-practices.mdx:59` (`npm ci`). The page never says what a layer *is*: an OCI content-addressed tar diff joined by overlayfs with copy-on-write. | Med | Add `package-lock.json` to the lab and use `npm ci`. Add a 3-line definition that cites the OCI image spec. Mention that deleting a file in a later layer does not make the image smaller. |
| 10 | `security/csrf-ssrf.mdx:184,205` | The old critical is fixed. Two gaps are left. (a) The IPv4-compatible range `::a.b.c.d` (for example `::127.0.0.1`, which is `::7f00:1`) and NAT64 `64:ff9b::/96` are not blocked. (b) The custom `lookup` always returns one address. Node's `autoSelectFamily` calls `lookup` with `{all:true}` and expects an array (*not verified, test it*). | Med | Block `::/96` and `64:ff9b::/96`. Handle `opts.all`. Or point to a maintained library or egress proxy, as line 125 already advises. |
| 11 | `kubernetes/pods-deployments.mdx:11,48,54,103` | `tested_with` says 1.35.10, but the prose says "verified with v1.34.1" (1.34 is about EOL). Line 48 says "never edit selector labels in place"; in fact `apps/v1` selectors are **immutable**. No StatefulSet, DaemonSet or Job comparison, which is a common interview question. Graceful shutdown is missing (`preStop`, SIGTERM, `terminationGracePeriodSeconds`, PDB). | Med | Say "immutable". Align the versions. Add a "Deployment vs StatefulSet vs DaemonSet" table and a "zero-downtime checklist". |
| 12 | `gitops/what-is-gitops.mdx:65-66` | Paraphrases the OpenGitOps principles as "stored in Git" and "agents inside the cluster". Principle 2 is "Versioned and Immutable" in any versioned store (Git, OCI, S3). Principle 3 does not require in-cluster agents. | Med | Quote the four principles word for word from opengitops.dev. Add "Git is the common choice, not the definition". |
| 13 | `ci-cd/pipeline-anatomy.mdx:36-70` | Never defines CI, Continuous Delivery and Continuous Deployment (a classic opener). Missing: "build once, promote the same artifact", environments and promotion, DORA's four keys, security stages. The Flow order `trigger->cache` (CNT-124) is still open. | Med | Add a definitions table (CI / CD / CD), a "build once" rule, and a DORA box with a link to dora.dev. |
| 14 | `security/supply-chain.mdx:41-77`, `platform/devsecops-pipeline.mdx:49-54` | No real incidents. The March 2026 `aquasecurity/trivy-action` tag hijack (CVE-2026-33634; 75–76 tags force-pushed; SHA pins were safe) proves the SHA-pinning rule. `tj-actions/changed-files` (2025) is another case. SLSA Build L1–L3 is not explained. The DevSecOps gates have no DAST. | Med | Add an "In the wild" box with 2 incidents and their sources, a SLSA levels table, and a DAST (ZAP) stage. |
| 15 | `security/oauth21-oidc-pkce.mdx:111,113`; `rate-limiting.mdx:12`; `xss-csp.mdx:140`; `sessions-vs-jwt.mdx:80-95` | CNT-121 is still fully open. `Buffer` does not exist in the browser. 429 comes from RFC 6585, not RFC 9110. No SSR `isomorphic-dompurify` note. No `store->auth` return step. | Low | Apply the CNT-121 acceptance criteria as written. |

Also worth noting (not in the top 15):
- `requests-limits-oom.mdx:20` and the QoS table say eviction goes strictly by QoS class. In fact the kubelet ranks by usage above requests, then Pod priority. QoS mainly sets `oom_score_adj`.
- Neither `probes.mdx` nor `requests-limits-oom.mdx` mentions Spring Boot Actuator `/actuator/health/{liveness,readiness}` or `-XX:MaxRAMPercentage`. These are natural hooks for a Java audience.
- Versions not checked against official release pages: Vault 2.2.2, Terraform 1.17, OpenTofu 1.13, Prometheus 3.16, Grafana 13.3, nginx 1.30.8/1.31.10, Trivy 0.76.2. Check them.
- `node:22-alpine3.21`: Alpine 3.21 is probably EOL (Nov 2026). Not verified.

---

## (c) Old backlog items in these sections

| ID | Item | Status | Evidence |
|---|---|---|---|
| CNT-001 | `github-actions` insecure example | **Fixed** | `github-actions.mdx:66-71`: SHA pins and `npm ci` |
| CNT-004 | Lab Dockerfile: `node_modules`, `HEALTHCHECK` | **Mostly fixed** | Both present now. Still `npm install` with no lockfile (`Dockerfile:8`) |
| CNT-007 | `docker-basics` / `kubectl-cheatsheet` stubs | **Fixed** | TL;DR, quiz, `tested_with` present; Docker 29.4.3 |
| CNT-008 | Stale k8s versions, DNAT | **Fixed** (DNAT); versions see CNT-116 | `service-routing.mdx:19,23` |
| CNT-009 | Lab `ingressClassName` / `securityContext` | **Fixed** | `ingress.yaml:7`, `deployment.yaml:17-31`. The class is still `nginx` (see finding 2) |
| CNT-012 | Launch GitOps | **Fixed** | 3 pages live |
| CNT-101 | SSRF "SAFE" sample (Critical) | **Fixed**, with residual gaps | `csrf-ssrf.mdx:126-213` pins the IP, handles mapped IPv6, adds CGNAT. Residual: finding 10 |
| CNT-102 | `remote-state-locking` HCL (Critical) | **Fixed** | `key_spec` at `:67`; gotcha scoped to < 1.8 at `:81` |
| CNT-103 | `kubectl-apply` Flow (Critical) | **Fixed** | `:93-97`: `ctrl->apiserver->kubelet`; kubelet runs probes |
| CNT-105 | `security-headers` repo drift | **Fixed**, small residual | Quiz option `:89` still says "Cloudflare Pages" |
| CNT-106 | `supply-chain` workflow table | **Fixed** | `:49-51` lists all 5 workflows, SHA-pinned (checked against `.github/workflows`) |
| CNT-108 | `non-root` lab description | **Open (regressed)** | The lab changed to `USER 1001:1001`; the page still says `USER nextjs` (finding 7) |
| CNT-109 | Compose adminer port | **Fixed** | `compose.mdx:118-120`: `127.0.0.1:8080` on `frontend` |
| CNT-110 | ASVS repo hosting | **Fixed** | `asvs-5-overview.mdx:72` |
| CNT-111 | Descriptions over 160 chars | **Fixed for the original 7**; new over-limit pages | `compliance-pci-gdpr-soc2`, `internal-vs-external-apis`, and 5 platform pages |
| CNT-114 | Flow return paths (`ssrf`, `gitops`) | **Fixed** | `csrf-ssrf.mdx:114`; `agent->git` removed |
| CNT-115 | `kubectl-apply` "not run" markers | **Fixed** | `:105,108` |
| CNT-116 | k8s version standardisation | **Open** | 1.35.10 (3 pages) vs "1.36 (docs)" (5) vs "1.37 (docs)" (`deploy-and-rollback`) vs "v1.34.1" in prose |
| CNT-117 | Diagrams on 4 note pages | **Fixed** (3 in scope) | `non-root`, `volumes`, `caching` each have a `<Diagram>` |
| CNT-118 | Diagrams on gitops/iac/k8s non-concepts | **Partly fixed** | DoD now exempts cheatsheet/decision. Notes `modules`, `remote-state-locking`, `helm-basics`, `requests-limits-oom` still have 0 diagrams |
| CNT-120 | `(docs)` / `// not run` in security | **Open** | 16 of 19 security pages have no "not run" marker; `tested_with` has no `(docs)` |
| CNT-121 | Minor snippet and RFC fixes | **Open** (all 4) | Finding 15 |
| CNT-124 | Edge kinds, pipeline order, `github_actions` key | **Open** | `probes.mdx:71` (`kind: 'response'` on a forward edge); `pipeline-anatomy.mdx:89`; `caching.mdx:12` |

**Still-open criticals:** none of the three CNT-10x criticals is open in its original form. The worst open
correctness items are now High: findings 1 to 3 and 5 to 6.

---

## (d) Coverage gaps for bank and fintech interviews (ranked)

"Exists" lists what I checked in the whole `content/docs` tree.

| Rank | Gap | Exists today | Suggested page |
|---|---|---|---|
| 1 | Kubernetes troubleshooting drills (CrashLoopBackOff, ImagePullBackOff, Pending, OOMKilled, Service with no endpoints, DNS) | Only cards in `kubectl-cheatsheet` and parts of `probes` and `requests-limits-oom` | `kubernetes/troubleshooting-pods`: a decision tree plus 6 drills with model answers |
| 2 | Encryption at rest and key management (KMS, envelope encryption, HSM, key rotation, PCI Req 3.6/3.7) | Mentions in `vault-secrets` (Transit, HSM unseal) and `configmaps-secrets` (etcd KMS) | `security/encryption-and-key-management` |
| 3 | mTLS and PKI (how the handshake works, a private CA, cert rotation, SPIFFE, service mesh) | Named in `internal-vs-external-apis` and `sso-architecture-keycloak`; not explained | `security/mtls-and-internal-pki` |
| 4 | PCI DSS v4.0.1 for developers (12 requirements, CDE, SAD, NIST vs PCI password rules) | One table row in `compliance-pci-gdpr-soc2`; `banking/regulation-for-developers` (not audited) | Extend the compliance page, or add `security/pci-dss-for-developers` |
| 5 | Zero-downtime deploys on Kubernetes (graceful shutdown, `preStop`, PDB, `maxUnavailable: 0`, connection draining, DB migrations with Flyway) | Strategies in `deploy-and-rollback`; SIGTERM in `foundations/linux-processes-signals` | `kubernetes/zero-downtime-rollouts`, linked to `spring/flyway-migrations` |
| 6 | Secrets rotation in practice (dual-secret overlap, DB credential rotation, rotation for K8s, ESO refresh) | Only "rotate" as a word in `secrets-management`; dynamic leases in `vault-secrets` | Add a "Rotation playbook" section to `secrets-management` |
| 7 | Security audit logging (what to log, tamper-evidence, retention, SIEM, ASVS V16) | `banking/audit-trail` (business audit), `elk-logging` | `security/security-logging` that links to `banking/audit-trail` |
| 8 | Linux and network troubleshooting for ops (`ss`, `dig`, `curl -v`, `tcpdump`, `openssl s_client`, disk/CPU/memory) | `foundations/networking-basics`, `firewall-basics`, `linux-*` (not audited) | Drill page: "the API is slow or unreachable, walk me through it" |
| 9 | Backup and DR in K8s/IaC (RPO/RTO, Velero, etcd snapshot, state-bucket restore) | `foundations/backups-and-dr` (has RPO) | Link from k8s/iac pages; add an etcd/Velero section |
| 10 | Java-specific DevSecOps (Spring Security password encoders, JDBC/JPA SQLi, Maven/Gradle supply chain, JVM in containers) | `spring/*` pages exist; not linked from these sections | Add a "Java/Spring" tab or link on the passwords, sql-injection, supply-chain, requests-limits and probes pages |
| 11 | OAuth for machine-to-machine and banking (Client Credentials, `private_key_jwt`, mTLS-bound tokens, FAPI 2.0) | Not covered | A section in `oauth21-oidc-pkce` |
| 12 | DORA metrics and SLSA levels | Only mentioned | Boxes in `pipeline-anatomy` and `supply-chain` |

---

## (e) Systemic issues and reusable fixes

1. **No interview layer on any of the 65 pages.** Interview-focused content lives only in `career/`, and nothing
   links there.
   *Fix:* add a reusable `<InterviewAnswer>` block (or a fixed `## Say it in an interview` section) to the concept
   and note templates. Fill it with 4 lines (definition, why, example, trade-off or when not), 2 follow-ups, and a
   "junior vs senior" line. Add one `## Troubleshooting drill` with a hidden model answer to each K8s, CI/CD and
   platform page. Add `career/devops-sre-interview` or `career/security-engineer-interview` to `related`.

2. **Practice is thin.** Almost every page has 2 quiz questions and only 7 pages have a runnable lab. Most
   commands are "not run" or "(docs)", for example `tofu`, which was never installed.
   *Fix:* raise the DoD to 4 or more quiz questions, at least one of them a scenario. Add one "Try it" lab per
   section using `kind`, `tofu-local-file` or `minibank`. Each lab gets a "break it, then fix it" step.

3. **The text drifts away from the repo.** The pages describe the site's own workflows, hosting and lab files, and
   those change: findings 1, 7 and 8, CNT-108 regression.
   *Fix:* stop pasting repo files by hand. Import them at build time (an MDX include of
   `.github/workflows/ci.yml`), or add a `pnpm qa:drift` check. It greps for known-stale words (`out/`,
   `not live`, `Pages`, `three workflows`) and checks that any block labelled "real file" matches the file on disk.

4. **Definitions are loose or missing on core terms** (OAuth, CI/CD, GitOps principles, image layer, Service
   proxying), and sources are paraphrased.
   *Fix:* add a required `## Definition` line to the template: one plain sentence, then the official wording quoted
   with its source (RFC, kubernetes.io glossary, OCI spec, opengitops.dev, dora.dev). Add a lint that fails if a
   concept page has no `> Source:` quote in its first 40 lines.

5. **B1 readability and the Java/bank context are both weak.** About a third of sentences are over 25 words and
   every paragraph is heavy with bold. All code is TypeScript or Node, and nothing is tied to PCI DSS or
   Cambodian banks, although `banking/`, `spring/` and `java/` pages exist.
   *Fix:* run a readability lint (sentence length, bold density) in `qa`. Add a `<ForJava>` tab and a
   "In a bank" callout to the template, filled on the passwords, SQLi, OAuth, secrets, probes, requests-limits,
   supply-chain and deploy pages. They link to existing `spring/` and `banking/` pages.

---

## Sources used to check facts

- Ingress NGINX retirement (Mar 2026): https://kubernetes.io/blog/2025/11/11/ingress-nginx-retirement/ and https://kubernetes.io/blog/2026/01/29/ingress-nginx-statement/
- kube-proxy IPVS deprecated in v1.35: https://www.kubernetes.dev/resources/keps/5495/ and https://kubernetes.io/docs/reference/networking/virtual-ips/
- trivy-action tag compromise (CVE-2026-33634): https://github.com/aquasecurity/trivy/security/advisories/GHSA-69fq-xp46-6x23 and https://www.aquasec.com/blog/trivy-supply-chain-attack/
- Checked from memory, not fetched in this audit: OWASP Top 10:2025 order, ASVS 5.0 chapters, NIST SP 800-63B-4 length rules, PCI DSS v4.0.1 requirement numbers, OAuth 2.1/RFC 9700 PKCE wording, OpenGitOps principle text, Alpine 3.21 EOL.
