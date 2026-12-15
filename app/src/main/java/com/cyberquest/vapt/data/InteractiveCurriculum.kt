package com.cyberquest.vapt.data

/** A small, curated teaching layer that turns interview prompts into a guided lesson. */
data class LessonModule(
    val overview: String,
    val whyItMatters: String,
    val flow: List<VisualStage>,
    val variants: String,
    val defenses: String,
    val memory: String
)

private data class CuratedLesson(
    val overview: String,
    val why: String,
    val flow: List<VisualStage>,
    val variants: String,
    val defense: String,
    val memory: String
)

private val attackLessons = mapOf(
    "dom-based xss" to CuratedLesson(
        "DOM-based cross-site scripting occurs when client-side code reads untrusted data, such as from a URL, and writes it into a dangerous browser sink. The unsafe flow can happen entirely in the browser without the server reflecting the value.",
        "A client-side route, search page, or widget can expose visitors to script execution in the site's origin if it trusts URL-controlled content.",
        listOf(VisualStage("URL or browser data", "A fragment, query parameter, or stored client value is read."), VisualStage("Client-side source", "JavaScript copies the value through application logic."), VisualStage("Dangerous sink", "An unsafe HTML or script sink interprets the value."), VisualStage("Safe data flow", "Use text-only DOM APIs and remove unsafe source-to-sink paths.")),
        "Unlike reflected or stored XSS, the vulnerable source-to-sink path may be entirely client-side. Frameworks can help but unsafe escape hatches remain risky.",
        "Prefer textContent and safe framework bindings, avoid innerHTML with untrusted values, review source-to-sink flows, and test routes in a controlled browser.",
        "DOM XSS: trace the browser SOURCE to the unsafe SINK; use text, not HTML."
    ),
    "reflected xss" to CuratedLesson(
        "Reflected XSS occurs when request data is immediately included in a response page without context-appropriate encoding. A victim usually has to follow a crafted link or submit a controlled request.",
        "The page can run in the trusted site origin for a victim who visits the triggering request. Exposure depends on reachability and the context where the value is rendered.",
        listOf(VisualStage("Crafted request", "Untrusted input arrives in a query or form field."), VisualStage("Immediate response", "The application places that value back into the response."), VisualStage("Unsafe rendering", "The browser interprets it as active content in a page context."), VisualStage("Encode on output", "Render as data using context-aware encoding and safe templates.")),
        "It is immediate and request-linked; stored XSS persists for later viewers, while DOM XSS may be client-side only.",
        "Use context-aware output encoding, safe templating, and appropriate security headers. Validate findings with a benign marker in an authorized test environment.",
        "Reflected = request comes back: encode it for the exact output context."
    ),
    "stored xss" to CuratedLesson(
        "Stored XSS occurs when untrusted content is saved and later rendered to users in an unsafe browser context. The dangerous content can be submitted once and reach many viewers later.",
        "Users with access to the affected page may be impacted, including privileged staff viewing comments, profiles, or support content.",
        listOf(VisualStage("Content submitted", "A user-controlled value is saved to an application record."), VisualStage("Persistence", "The value remains in a database or content store."), VisualStage("Later page view", "Another user loads the record in a browser."), VisualStage("Safe rendering", "Encode at the point of output and sanitize only for intended rich text.")),
        "Stored XSS persists; reflected XSS returns immediately; DOM XSS follows a client-side source and sink.",
        "Encode output by context on every rendering path, use safe templates, constrain rich-text features, and review admin and notification views too.",
        "Stored = saved then served: every render must treat it as untrusted."
    ),
    "insecure deserialization" to CuratedLesson(
        "Insecure deserialization happens when an application accepts serialized data and reconstructs objects without safely controlling the format, integrity, or allowed types. Some object formats can trigger dangerous behavior during reconstruction.",
        "Impact ranges from unexpected state changes to code execution depending on the serializer, available object types, and application privileges.",
        listOf(VisualStage("Serialized input", "A request, cookie, or queue message carries structured object data."), VisualStage("Trust assumption", "The application accepts the representation as authentic."), VisualStage("Object reconstruction", "Unsafe types or hooks may cause unintended behavior."), VisualStage("Safer formats", "Use simple data formats, validate schemas, authenticate messages, and restrict types.")),
        "Risks differ between native object serializers, signed tokens, and data-only formats. Signing helps integrity but does not make unsafe object types safe.",
        "Avoid native object deserialization for untrusted data, use allowlisted types and schema validation, authenticate messages, and keep libraries patched.",
        "Treat serialized input as untrusted: data-only format, schema, allowlist, integrity."
    ),
    "session hijacking" to CuratedLesson(
        "Session hijacking is unauthorized use of a valid session identifier or token to act as another user. Tokens may be exposed through malware, insecure transport, cross-site scripting, or weak session handling.",
        "A stolen session can bypass password checks until it expires or is revoked. The impact is tied to the privileges and lifetime of that session.",
        listOf(VisualStage("Session created", "The service issues a token after authentication."), VisualStage("Token exposed", "Weak transport, storage, or page security leaks the token."), VisualStage("Token replayed", "A different party presents the valid token."), VisualStage("Protect and revoke", "Use TLS, secure cookie flags, rotation, short lifetimes, and server-side revocation.")),
        "Session fixation plants a known token before login; hijacking steals or reuses an active token. Both require strong lifecycle controls.",
        "Use unpredictable session IDs, rotate after authentication and privilege changes, set Secure/HttpOnly/SameSite cookies, expire and revoke sessions, and protect against XSS.",
        "Protect the token in transit and storage; rotate it at login; revoke it when risk appears."
    ),
    "clickjacking" to CuratedLesson(
        "Clickjacking tricks a user into interacting with a page element they cannot clearly see, often by framing a trusted site under misleading content. It abuses the user's real clicks rather than stealing credentials directly.",
        "A victim may unknowingly trigger sensitive actions if the site allows framing and lacks confirmation for high-impact operations.",
        listOf(VisualStage("Trusted page", "A sensitive action is available on a legitimate site."), VisualStage("Hidden frame", "Another page embeds or overlays the trusted interface."), VisualStage("Misleading prompt", "The victim's click lands on the concealed action."), VisualStage("Frame protection", "Restrict framing and require clear confirmation for sensitive changes.")),
        "UI redressing can use transparent frames, overlays, or cursor tricks. It differs from CSRF because the victim is actively clicking, though defenses may overlap.",
        "Set a restrictive Content-Security-Policy frame-ancestors directive, use X-Frame-Options for legacy support, and add reauthentication or clear confirmation for sensitive actions.",
        "If a page must not be framed, say so in frame-ancestors and protect sensitive clicks."
    ),
    "open redirect" to CuratedLesson(
        "An open redirect lets an untrusted input control where a trusted site sends the browser. The destination may look credible because the link begins on a familiar domain.",
        "It can support convincing phishing and may undermine authentication flows if redirect destinations are not constrained. It does not automatically mean the destination site is compromised.",
        listOf(VisualStage("Trusted link", "A message points to a legitimate application domain."), VisualStage("Untrusted destination", "A parameter names an external redirect target."), VisualStage("Browser leaves site", "The application forwards the visitor without checking the destination."), VisualStage("Destination allowlist", "Use server-side route IDs or allowlisted destinations.")),
        "Redirects in OAuth or login flows need exact callback validation. Relative paths can still be abused if parsing is inconsistent.",
        "Avoid user-controlled redirect URLs; use a fixed route map or strict allowlist, normalize before comparison, and validate callback URIs exactly.",
        "Trusted entry, untrusted exit: validate the destination before redirecting."
    ),
    "dictionary attack" to CuratedLesson(
        "A dictionary attack tries a prepared list of likely passwords or keys rather than every possible combination. It relies on common choices, leaked patterns, and predictable substitutions.",
        "Weak or reused passwords can be found quickly, especially when hashes are exposed and stored with fast algorithms.",
        listOf(VisualStage("Candidate list", "Common and previously exposed secrets form a guess set."), VisualStage("Target", "The attacker tests guesses online or against stolen password hashes."), VisualStage("Weak secret match", "Predictable choices appear early in the list."), VisualStage("Raise guess cost", "Use unique passwords, slow password hashing, MFA, and rate limits.")),
        "Online attempts are constrained by service controls; offline cracking depends on hash type, salt, work factor, and hardware.",
        "Use password-specific hashing such as Argon2id or bcrypt with unique salts, screen against known-compromised passwords, rate-limit logins, and enable MFA.",
        "Common guesses are cheap to try: choose unique secrets and make each guess expensive."
    ),
    "spear phishing" to CuratedLesson(
        "Spear phishing is a tailored phishing attempt aimed at a particular person, team, or role. Public details and workplace context make the request feel familiar and urgent.",
        "Finance, IT, and leadership roles may be targeted for payments, credentials, or access. A convincing message still needs independent verification before action.",
        listOf(VisualStage("Target research", "Public or stolen context is gathered about a person or role."), VisualStage("Personalized lure", "The message imitates a known workflow, colleague, or supplier."), VisualStage("High-impact request", "The recipient is pressured to disclose, open, pay, or approve."), VisualStage("Out-of-band check", "Verify through a separate known channel and report suspicious contact.")),
        "Whaling focuses on senior leaders; business email compromise targets business communications; broad phishing uses less tailored lures.",
        "Require independent payment and account-change verification, phishing-resistant MFA, clear reporting, and supportive practice that avoids blame.",
        "Personal details can make a lie feel true: verify through a second channel."
    ),
    "sql injection" to CuratedLesson(
        "SQL injection happens when an application mixes untrusted input into a database command. The database then interprets part of that input as query logic instead of treating it only as a value. The root cause is a broken boundary between code and data.",
        "A weak query can expose or change records beyond the user's intended access. Severity depends on the database privileges, reachable data, and the controls around the affected function.",
        listOf(VisualStage("Form input", "A user supplied value reaches a database-backed feature."), VisualStage("Unsafe construction", "The application builds a query by joining input into command text."), VisualStage("Database interpretation", "Input can change the meaning of the query if code and data are mixed."), VisualStage("Safe boundary", "A parameterized query sends the command and values separately.")),
        "Common forms include error-based, boolean or time-based blind, and union-style behavior. These describe observable behavior; they are not a reason to run destructive tests.",
        "Use prepared statements with bound parameters, least-privilege database accounts, safe error handling, and review of every query path. Validate with an approved, non-destructive test and minimal evidence.",
        "DATA stays DATA: parameterize values, restrict database rights, and verify safely."
    ),
    "cross-site scripting" to CuratedLesson(
        "Cross-site scripting (XSS) occurs when untrusted content reaches a browser context where it is interpreted as active markup or script. The key question is where the value is inserted and whether it is encoded for that exact context.",
        "A successful issue can act with the affected site's browser trust, potentially exposing session data or performing actions as the user. The impact depends on browser protections, cookie settings, and the victim's privileges.",
        listOf(VisualStage("Untrusted content", "A value enters through a form, URL, API, or stored record."), VisualStage("Application handling", "The value is stored or reflected into a page."), VisualStage("Browser context", "Unsafe output handling lets the browser interpret data as active content."), VisualStage("Contextual encoding", "Encode output for HTML, attribute, URL, or script context; use safe DOM APIs.")),
        "Reflected XSS returns in the immediate response; stored XSS persists and reaches later viewers; DOM-based XSS comes from unsafe client-side data flow.",
        "Prefer context-aware output encoding, safe templating and DOM APIs, input constraints, and a restrictive Content Security Policy as defense in depth. Set cookies HttpOnly and SameSite where appropriate.",
        "Escape at OUTPUT: find the browser context, encode there, and use safe DOM sinks."
    ),
    "csrf" to CuratedLesson(
        "Cross-site request forgery (CSRF) tricks a browser that is already signed in into sending an unwanted state-changing request. Browsers may attach the victim's cookies automatically, so the application must check that the action was intentionally initiated.",
        "An exposed action can be triggered with the victim's privileges, such as changing account settings. CSRF does not by itself reveal the user's password; it abuses ambient browser credentials.",
        listOf(VisualStage("Signed-in session", "The browser holds a valid session cookie."), VisualStage("Cross-site lure", "A different site causes the browser to attempt a state change."), VisualStage("Cookie attached", "The browser may attach the target site's cookie automatically."), VisualStage("Intent check", "A CSRF token and origin checks reject requests the user did not initiate.")),
        "Risks differ for form submissions, JSON APIs, and actions protected by SameSite cookies. XSS can often bypass CSRF defenses, so both issues matter.",
        "Require unpredictable anti-CSRF tokens for state changes, validate Origin or Referer where suitable, use SameSite cookies, and never use GET for state-changing actions.",
        "CSRF = Cookie travels, Request needs proof: token + origin + safe cookie policy."
    ),
    "idor" to CuratedLesson(
        "Insecure Direct Object Reference (IDOR), often grouped under broken access control, appears when a request names an object but the server does not confirm that the current user may access that specific object.",
        "Changing an identifier can expose or modify another user's data. Random IDs make guessing harder but do not replace server-side authorization.",
        listOf(VisualStage("Authenticated user", "A user makes a valid request with their own session."), VisualStage("Object identifier", "The request points to a record, file, invoice, or account."), VisualStage("Missing ownership check", "The server loads the object without checking the user's relationship to it."), VisualStage("Per-object authorization", "The server checks access for this user and this object on every request.")),
        "Read-only exposure and unauthorized modification are different impacts. The same flaw may occur in APIs, exports, downloads, or nested resources.",
        "Enforce authorization on the server for every object and action, scope queries to the current user's allowed records, and test with two controlled accounts.",
        "An ID is an address, not permission: check user + object + action every time."
    ),
    "ssrf" to CuratedLesson(
        "Server-side request forgery (SSRF) occurs when an application fetches a URL or resource chosen by a user without restricting where the server may connect. The server becomes a network vantage point.",
        "The impact can include access to internal services or unintended outbound requests. Cloud metadata and private networks require strong isolation; reachability and response handling determine actual exposure.",
        listOf(VisualStage("User supplied destination", "A feature accepts a URL, image, webhook, or import source."), VisualStage("Server fetch", "The application makes the outbound request from its own network."), VisualStage("Unexpected network reach", "Weak destination controls may allow internal or sensitive destinations."), VisualStage("Egress guardrail", "Allowlist destinations, block private ranges, and constrain outbound network paths.")),
        "Blind SSRF may show no response to the user; callback behavior can still reveal that a request occurred. Redirects and DNS changes can bypass naïve checks.",
        "Use strict destination allowlists, parse and revalidate every redirect, block private and link-local ranges after DNS resolution, restrict egress, and avoid returning raw internal responses.",
        "Server fetches need a destination gate: allowlist, resolve, recheck, and limit egress."
    ),
    "command injection" to CuratedLesson(
        "Command injection happens when untrusted input is passed into an operating-system command in a way that changes the command's structure. It is different from SQL injection because the interpreter is the operating-system shell or process interface.",
        "The application may perform actions with its own operating-system privileges. Impact is determined by the service account, exposed command path, and containment controls.",
        listOf(VisualStage("Feature input", "A request reaches a feature that invokes an external process."), VisualStage("Unsafe command string", "Input is concatenated into shell syntax."), VisualStage("Process boundary crossed", "The interpreter may treat input as additional command structure."), VisualStage("Fixed arguments", "Avoid the shell, use APIs and argument arrays, validate choices, and run with low privilege.")),
        "The flaw may be direct or blind, and may occur in wrappers, file conversion, diagnostics, or administrative tooling.",
        "Avoid shell invocation when a library exists; otherwise pass fixed executable and argument arrays, strictly validate inputs, use least privilege, and isolate the process.",
        "Never build a shell sentence from user text: fixed program, fixed arguments, least privilege."
    ),
    "path traversal" to CuratedLesson(
        "Path traversal occurs when user-controlled path components let a request escape its intended directory. It is a failure to enforce the boundary between a permitted file area and the rest of the filesystem.",
        "Depending on permissions, an attacker may read or overwrite files the feature was meant to keep out of reach. Canonicalization and platform-specific path behavior matter.",
        listOf(VisualStage("File request", "A download, preview, or import feature accepts a file name."), VisualStage("Path composition", "The application joins the value to a base directory."), VisualStage("Boundary escape", "Unnormalized path segments or alternate separators may leave the base."), VisualStage("Constrained lookup", "Resolve canonical paths and confirm they remain under an allowed root.")),
        "Traversal can affect reads or writes and may use encoded separators, alternate path forms, or symlinks. Treat archive extraction as a related boundary risk.",
        "Map opaque IDs to server-side files, canonicalize and verify containment, reject unexpected path forms, and run with filesystem permissions limited to the feature's needs.",
        "Resolve then re-check: the final canonical path must stay inside the allowed root."
    ),
    "xxe" to CuratedLesson(
        "XML external entity (XXE) issues happen when an XML parser processes attacker-controlled external entity declarations. A parser may attempt to load local files or make network requests while resolving them.",
        "Depending on parser configuration and network placement, this can disclose data or trigger server-side requests. Modern parser defaults vary, so verify actual configuration.",
        listOf(VisualStage("XML input", "An application accepts XML from a document, API, or integration."), VisualStage("Entity declaration", "The document references an external resource."), VisualStage("Parser resolution", "An unsafe parser attempts to load that resource."), VisualStage("Safe parser", "Disable DTD and external entity resolution; use safer formats when possible.")),
        "Some cases are in-band and return content; blind cases may create observable outbound requests without returning the data.",
        "Disable DTDs and external entities, use hardened parser settings, patch libraries, and restrict outbound network access from parsing services.",
        "XML parser: DTD off, external entities off, egress restricted."
    ),
    "phishing" to CuratedLesson(
        "Phishing is social engineering that impersonates a trusted person or service to influence a recipient into disclosing information, opening content, or approving an action. It exploits trust and attention, not a software bug alone.",
        "Credential theft, fraudulent payments, malware delivery, and unauthorized approvals are common outcomes. Targeting and context affect the likelihood of success.",
        listOf(VisualStage("Trust cue", "A message borrows a familiar brand, person, or urgent situation."), VisualStage("Action request", "The recipient is asked to sign in, open a file, pay, or approve."), VisualStage("Decision moment", "Pressure or a lookalike destination can hide warning signs."), VisualStage("Verify independently", "Use a known channel, report the message, and require strong authentication.")),
        "Spear phishing targets a person or role with tailored context; business email compromise impersonates or compromises a business identity; smishing uses SMS.",
        "Use phishing-resistant MFA where available, independent approval for sensitive payments, email authentication, reporting workflows, and supportive awareness exercises.",
        "Pause, inspect, verify through a separate trusted channel, then report."
    ),
    "ransomware" to CuratedLesson(
        "Ransomware is malicious activity that makes data or systems unavailable, commonly through encryption or disruption. Many incidents also involve data theft and pressure to publish it.",
        "Operations, safety, privacy, and recovery can all be affected. Payment does not guarantee recovery or deletion of stolen data.",
        listOf(VisualStage("Initial access", "A threat actor gains a foothold through a compromised account or vulnerable system."), VisualStage("Spread and access", "The actor seeks systems, credentials, and reachable data."), VisualStage("Disruption", "Files or services are encrypted, deleted, or made unavailable."), VisualStage("Contain and recover", "Isolate safely, preserve evidence, restore clean tested backups, and coordinate response.")),
        "Some campaigns focus on encryption; others emphasize data theft, extortion, or service disruption. Entry methods and tooling vary.",
        "Maintain offline or immutable tested backups, patch exposed systems, use MFA and segmentation, monitor endpoint behavior, and rehearse incident response.",
        "Resilience is practiced before the incident: isolate, preserve, restore clean, learn."
    ),
    "brute-force attack" to CuratedLesson(
        "A brute-force attack repeatedly tries candidate credentials until one works. It targets weak or reused secrets and is made more feasible by unlimited attempts or exposed authentication endpoints.",
        "Account takeover can follow, especially when passwords are reused or privileged accounts lack additional protection.",
        listOf(VisualStage("Login surface", "An authentication endpoint accepts repeated attempts."), VisualStage("Candidate attempts", "Automated guesses are tried against one or more accounts."), VisualStage("Weak guardrails", "No throttling or monitoring allows repeated attempts to continue."), VisualStage("Layered controls", "Rate limits, MFA, breached-password checks, and alerts reduce risk.")),
        "Online brute force targets a live login; offline cracking tests hashes obtained elsewhere. Credential stuffing uses known leaked pairs rather than generating guesses.",
        "Use MFA, rate limits with careful lockout design, breached-password screening, strong password hashing, and anomaly alerts. Never test accounts without explicit scope.",
        "Slow attempts, block known-bad passwords, add MFA, and alert on patterns."
    ),
    "credential stuffing" to CuratedLesson(
        "Credential stuffing automates login attempts using username-password pairs exposed in earlier breaches. It succeeds when people reuse passwords across services.",
        "Even a well-built login can be affected if credentials were reused elsewhere. Successful attempts may look like ordinary sign-ins unless behavior is monitored.",
        listOf(VisualStage("Old breach data", "Previously exposed credential pairs are collected by criminals."), VisualStage("Reuse assumption", "The same pair is tried at another service."), VisualStage("Login attempts", "Many accounts are tested, often at low rates to evade simple thresholds."), VisualStage("Reuse resistance", "Unique passwords, MFA, risk-aware rate limits, and alerts interrupt the chain.")),
        "Unlike brute-force guessing, stuffing reuses real credential pairs. Password spraying tries a small set of common passwords across many accounts.",
        "Encourage unique passwords with a password manager, check passwords against breach lists safely, add phishing-resistant MFA, and monitor distributed login patterns.",
        "Stuffing = reused pairs: unique passwords + MFA + behavior-aware defense."
    ),
    "ddos" to CuratedLesson(
        "A distributed denial-of-service (DDoS) attack overwhelms a service or its dependencies with traffic or expensive requests from many sources, reducing availability for legitimate users.",
        "The bottleneck may be network capacity, connection state, application work, or a shared dependency. A larger server alone may not address the limiting layer.",
        listOf(VisualStage("Many sources", "Distributed systems send traffic toward one service."), VisualStage("Shared bottleneck", "Network, connection, application, or dependency capacity is consumed."), VisualStage("Legitimate users wait", "Normal requests time out or cannot reach the service."), VisualStage("Absorb and recover", "Upstream filtering, caching, rate limits, autoscaling, and response plans reduce impact.")),
        "Volumetric attacks consume bandwidth; protocol attacks stress network state; application-layer attacks target costly endpoints.",
        "Plan with an upstream DDoS provider, rate limit appropriately, cache safe content, protect expensive endpoints, monitor dependencies, and rehearse failover.",
        "Find the bottleneck layer: network, protocol, application, or dependency."
    ),
    "buffer overflow" to CuratedLesson(
        "A buffer overflow occurs when a program writes more data into a fixed-size memory region than it can hold. Neighboring memory may be corrupted, causing crashes or, in some cases, control-flow compromise.",
        "The result ranges from denial of service to code execution, depending on the bug, process privileges, and platform mitigations.",
        listOf(VisualStage("Fixed-size buffer", "A program reserves a bounded memory region."), VisualStage("Input exceeds bounds", "Length is not checked before data is copied or written."), VisualStage("Memory corruption", "Adjacent state can be overwritten or the process can crash."), VisualStage("Safe bounds", "Use memory-safe languages and APIs, validate lengths, and enable platform mitigations.")),
        "Stack and heap overflows describe different memory regions. Integer overflow can also produce a too-small allocation and lead to an overrun.",
        "Prefer memory-safe languages, bounds-checked APIs, fuzzing, compiler protections, ASLR, and least privilege. Mitigations reduce impact but do not fix the defect.",
        "Check length before copy; memory-safe code prevents the boundary from being crossed."
    ),
    "supply chain attack" to CuratedLesson(
        "A software supply-chain attack compromises a dependency, build tool, update channel, or delivery process so malicious or vulnerable code reaches downstream users through a trusted path.",
        "A single upstream compromise can affect many organizations. Provenance and visibility determine how quickly teams can identify exposure.",
        listOf(VisualStage("Trusted component", "A team adopts a dependency, tool, or update source."), VisualStage("Upstream compromise", "A maintainer account, package, or build pipeline is altered."), VisualStage("Downstream delivery", "The affected component enters builds or production."), VisualStage("Verify provenance", "Pin, inventory, review, sign, monitor, and update components deliberately.")),
        "Risk can enter through source code, packages, build systems, developer credentials, or vendor updates.",
        "Maintain an SBOM, pin and verify dependencies, protect build identities, review provenance and signatures, monitor advisories, and rehearse response.",
        "Know what entered the build, who supplied it, and how it was verified."
    )
)

private val conceptLessons = mapOf(
    "cvss" to CuratedLesson("CVSS is a standardized way to describe technical vulnerability severity using defined metrics. It gives teams a consistent starting point for comparing findings, not a complete business-risk decision.", "Exposure, exploit availability, affected assets, compensating controls, and business impact can change remediation priority even when the base score is unchanged.", listOf(VisualStage("Describe", "Identify the vulnerability characteristics."), VisualStage("Score", "Apply the relevant CVSS metric group consistently."), VisualStage("Contextualize", "Add asset exposure and business importance."), VisualStage("Prioritize", "Choose action using technical severity plus real operational risk.")), "Base metrics describe intrinsic severity; temporal metrics reflect changing exploit context; environmental metrics adapt to a specific organization.", "Record the vector and version, explain assumptions, and pair the score with asset context and a clear remediation deadline.", "CVSS is a severity signal; context turns it into a priority."),
    "cia triad" to CuratedLesson("The CIA triad groups three security goals: confidentiality limits disclosure, integrity protects accuracy and trustworthiness, and availability keeps systems usable when needed.", "It helps teams explain what a threat or control is protecting and what kind of harm a failure could cause.", listOf(VisualStage("Confidentiality", "Only authorized people and systems can see the data."), VisualStage("Integrity", "Data and processes remain accurate and trustworthy."), VisualStage("Availability", "Authorized users can access services when needed."), VisualStage("Apply", "Map each control and finding to the goal it affects.")), "Some incidents affect more than one goal; ransomware can affect availability and integrity, while data theft harms confidentiality.", "Use access control, integrity checks and change control, resilient architecture, tested backups, and monitoring together.", "CIA: keep data private, correct, and available."),
    "least privilege" to CuratedLesson("Least privilege gives each identity only the permissions needed for its current task, for only as long as needed. It limits the damage when an account or process is misused.", "Broad permissions turn a small compromise into a larger one and make accidental changes more likely.", listOf(VisualStage("Identity", "A user, service, or workload requests an operation."), VisualStage("Permission", "A policy grants more rights than the task requires."), VisualStage("Unneeded reach", "Compromise or error can affect extra systems or data."), VisualStage("Narrow access", "Grant minimal roles, time-bound elevation, and review access.")), "Apply least privilege to people, service accounts, cloud roles, API tokens, and network paths.", "Use role-based access, just-in-time elevation, periodic reviews, short-lived credentials, and audit logging.", "Need-to-do, not nice-to-have: minimum rights, minimum time."),
    "tls" to CuratedLesson("TLS protects data in transit by establishing encryption and authenticating the server through certificates. Correct configuration and certificate validation are essential; encryption without identity checks can still connect to the wrong peer.", "TLS reduces interception and tampering risk on the network path but does not protect compromised endpoints or data after it reaches the application.", listOf(VisualStage("Client hello", "The client and server negotiate supported parameters."), VisualStage("Certificate check", "The client validates the server identity and certificate chain."), VisualStage("Session keys", "Both sides establish keys for protected communication."), VisualStage("Protected traffic", "Application data is encrypted and integrity-checked in transit.")), "TLS versions and cipher suites evolve. Certificate pinning can add constraints in some apps but creates operational risks if rotation is mishandled.", "Use supported TLS versions, valid certificates, secure configuration, automatic renewal, and monitoring. Do not disable certificate validation to silence errors.", "Encrypt the pipe AND verify the peer."),
    "vapt" to CuratedLesson("Vulnerability Assessment and Penetration Testing combines broad identification and prioritization of weaknesses with controlled validation of selected risks. A good engagement has authorization, scope, safety limits, evidence, and remediation guidance.", "Scanning alone can miss context or produce false positives; validation alone can miss breadth. Together they give teams a clearer picture of technical and practical risk.", listOf(VisualStage("Authorize", "Agree on targets, methods, contacts, and stop conditions."), VisualStage("Discover", "Identify assets and candidate weaknesses safely."), VisualStage("Validate", "Confirm selected findings with minimal-impact evidence."), VisualStage("Improve", "Report, remediate, and retest the agreed scope.")), "External, internal, black-box, grey-box, and white-box assessments differ in vantage point and information access.", "Use written rules of engagement, non-destructive validation, protected evidence handling, clear reporting, and focused retesting.", "Scope → Discover → Validate → Report → Retest."),
    "nmap" to CuratedLesson("Nmap is a network discovery and security-auditing tool used to identify reachable hosts, exposed ports, and, when requested, service details. Results describe what the scanner observed from its network position; they are not a complete inventory or proof of vulnerability.", "Unapproved or aggressive scans can disrupt fragile devices and violate engagement limits. A careful scan plan reduces noise and makes results useful.", listOf(VisualStage("Scope first", "Confirm authorized IP ranges, timing, and permitted scan intensity."), VisualStage("Host discovery", "Determine which approved systems appear reachable."), VisualStage("Port observation", "Check selected services and validate surprising results."), VisualStage("Report carefully", "Record vantage point, options, time, and limitations.")), "Host discovery, TCP or UDP port checks, and service/version detection answer different questions and create different traffic.", "Use explicit allowlists, conservative timing, approved options, and manual confirmation. Protect scan results as sensitive asset data.", "Host → Port → Service → Validate, always inside scope."),
    "password hashing" to CuratedLesson("Password hashing stores a one-way verifier rather than a recoverable password. A password-specific hashing function deliberately uses work and a unique salt so large-scale guessing becomes more expensive.", "Fast general-purpose hashes are designed for speed and are poor choices for password storage. A stolen database should not immediately reveal users' passwords.", listOf(VisualStage("Password chosen", "A user creates a secret that should not be stored in plain text."), VisualStage("Unique salt", "A random per-password salt prevents identical passwords sharing a hash."), VisualStage("Slow derivation", "A password hashing function increases the cost of each guess."), VisualStage("Safe verification", "The server recomputes with stored parameters and compares safely.")), "Argon2id is a strong modern option; bcrypt and scrypt are also widely used. Parameters must fit the service and be reviewed over time.", "Use a vetted password-hashing library with a unique salt, tuned work factor, protected reset flows, and MFA. Never invent a custom scheme.", "Salt uniquely, hash slowly, verify with a proven password KDF."),
    "incident response" to CuratedLesson("Incident response is the organized process for preparing for, identifying, containing, removing, and recovering from security incidents while learning from what happened.", "A practiced response reduces confusion, preserves evidence, limits spread, and restores services in a controlled way.", listOf(VisualStage("Prepare", "Define roles, contacts, playbooks, access, and recovery options."), VisualStage("Detect and analyze", "Correlate signals and decide whether an incident is occurring."), VisualStage("Contain and eradicate", "Limit impact, preserve evidence, and remove the cause."), VisualStage("Recover and learn", "Restore safely, monitor, notify as required, and improve controls.")), "A playbook may differ for ransomware, account compromise, data exposure, or service disruption, but roles and evidence practices should be clear.", "Practice tabletop exercises, protect backups and logs, define escalation paths, and document decisions with timestamps.", "Prepare → Detect → Contain → Eradicate → Recover → Learn.")
)

fun lessonModule(question: InterviewQuestion): LessonModule {
    val key = question.topic.lowercase()
    val curated = attackLessons.entries.firstOrNull { key.contains(it.key) }?.value
        ?: conceptLessons.entries.firstOrNull { key.contains(it.key) }?.value
    val base = curated ?: CuratedLesson(
        overview = question.answer.substringBefore(" In an interview").trim() + " In practice, understand the conditions that make this concept relevant, the system boundary involved, and what evidence would confirm it. Separate what is observed from what is assumed.",
        why = "This topic matters because it shapes how an assessor selects checks, interprets results, and explains security impact. Its real priority depends on the affected asset, exposure, likelihood, and business context.",
        flow = visualStages(question.category, question.topic),
        variants = "Consider where this concept appears: the user or service involved, the data or asset at risk, the trust boundary, and whether the behavior is preventive, detective, or corrective.",
        defense = "Start with written scope and a clear expected behavior. Validate with the lowest-risk evidence available, apply the relevant control, and retest the original condition. Record limitations and avoid treating a tool result as proof.",
        memory = memoryHook(question.topic, question.category)
    )
    return LessonModule(base.overview, base.why, base.flow, base.variants, base.defense, base.memory)
}
