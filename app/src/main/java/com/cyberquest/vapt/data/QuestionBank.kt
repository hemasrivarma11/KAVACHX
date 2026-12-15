package com.cyberquest.vapt.data

import android.content.Context
import org.json.JSONArray

data class InterviewQuestion(
    val id: Int,
    val category: String,
    val topic: String,
    val question: String,
    val answer: String
)

fun loadQuestionBank(context: Context): List<InterviewQuestion> {
    val source = context.assets.open("questions.json").bufferedReader().use { it.readText() }
    val array = JSONArray(source)
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        InterviewQuestion(
            id = item.getInt("id"),
            category = item.getString("category"),
            topic = item.getString("topic"),
            question = item.getString("question"),
            answer = item.getString("answer")
        )
    }
}

fun InterviewQuestion.isConceptCard() = (id - 1) % 10 == 0

fun memoryHook(topic: String, category: String): String {
    val key = topic.lowercase()
    return when {
        key.contains("sql injection") -> "Keep DATA apart from CODE: use parameterized queries."
        key.contains("dom-based xss") -> "Trace the browser SOURCE to the unsafe SINK; render untrusted values as text."
        key.contains("stored xss") -> "Stored means saved then served: encode every output path."
        key.contains("reflected xss") -> "Reflected means request comes back: encode for the exact output context."
        key.contains("cross-site scripting") || key.contains("xss") -> "Escape at OUTPUT. Encode for the exact browser context."
        key == "csrf" -> "Token proves intent: require a valid anti-CSRF token for state changes."
        key == "idor" -> "An Object ID is not Access Rights. Authorize every object request."
        key.contains("ssrf") -> "Server fetch needs a destination gate: allowlist, recheck, and limit egress."
        key.contains("path traversal") -> "Resolve the canonical path, then prove it stays inside the allowed root."
        key.contains("xxe") -> "XML parser: DTD off, external entities off, outbound access restricted."
        key.contains("command injection") -> "Never build a shell sentence from user text: fixed arguments, least privilege."
        key.contains("open redirect") -> "Trusted entry, untrusted exit: validate the destination before redirecting."
        key.contains("clickjacking") -> "Block unwanted framing and make sensitive actions explicit."
        key.contains("deserialization") -> "Untrusted serialized data: schema, allowlist, integrity, safe types."
        key.contains("session hijacking") -> "Protect tokens in transit and storage; rotate at login; revoke on risk."
        key.contains("phishing") -> "Pause, inspect, verify through a separate trusted channel, then report."
        key.contains("ransomware") -> "Prepare before impact: isolate, preserve, restore clean, learn."
        key.contains("credential stuffing") -> "Stuffing reuses breached pairs: unique passwords, MFA, behavior-aware defense."
        key.contains("brute-force") || key.contains("dictionary attack") -> "Make guessing costly: rate limits, slow hashes, MFA, and alerts."
        key.contains("ddos") || key.contains("denial-of-service") -> "Find the bottleneck layer: network, protocol, application, or dependency."
        key.contains("buffer overflow") -> "Check lengths before writes; memory-safe code keeps the boundary intact."
        key.contains("supply chain") -> "Know what entered the build, who supplied it, and how it was verified."
        key.contains("deauthentication") -> "Protect management frames, use WPA3 where supported, and monitor disconnect patterns."
        key.contains("wpa3") -> "WPA3 improves authentication; secure setup and current firmware still matter."
        key == "risk" -> "Think L × I: likelihood times impact, then add real-world context."
        key == "cia triad" -> "CIA: keep it Confidential, correct (Integrity), and Available."
        key == "tls" -> "Protect the pipe and verify the peer: encryption alone is not enough."
        key == "least privilege" -> "Need-to-do, not nice-to-have: grant only required access."
        key == "reconnaissance" -> "Know before you probe: collect, confirm, then test within scope."
        key == "nmap" -> "Host → Port → Service → Validate. A scan is a starting point."
        key.contains("cvss") -> "A score is a signal, not the whole story: add exposure and business impact."
        key.contains("password hashing") -> "Salt, slow, strong: unique salts and a password-hashing function."
        key == "vapt" -> "Scope → Discover → Validate → Report → Retest."
        key == "penetration testing" -> "Permission first, safe proof second, clear impact third."
        key == "http" || key == "https" -> "Request, response, trust: inspect all three parts of the exchange."
        key.contains("privilege escalation") -> "Find the boundary, prove the excess, reduce the permission."
        key.contains("incident response") -> "Prepare → Detect → Contain → Eradicate → Recover → Learn."
        category.contains("Reporting") -> "Who, where, evidence, impact, fix, retest: make each finding actionable."
        category.contains("Reconnaissance") -> "Source → Corroborate → Scope: separate facts from assumptions."
        category.contains("Web") -> "Trace source → trust boundary → sink; validate access and encode at the right layer."
        category.contains("Network") -> "Asset → path → service → control: follow the traffic end to end."
        category.contains("Cloud") -> "Identity → resource policy → exposure → audit: check each cloud boundary."
        category.contains("Wireless") -> "Client → access point → encryption → management: inspect each wireless boundary."
        category.contains("Mobile") -> "App → device storage → network → backend: test the full mobile data path."
        category.contains("Cryptography") -> "Protect data at rest and in transit; verify keys, algorithms, and peers."
        category.contains("Systems") -> "Input → process boundary → privilege → telemetry: reduce reach at each step."
        category.contains("Threats") -> "Signal → context → decision → response: correlate before escalating."
        category.contains("Tools") -> "A tool finding is a lead: confirm target, conditions, and evidence."
        category.contains("Reporting") -> "Who, where, evidence, impact, fix, retest: make findings actionable."
        category.contains("Security Engineering") -> "Design → build → deploy → monitor: carry controls through the lifecycle."
        else -> "Context → Evidence → Impact: explain what it is, prove it, then prioritize it."
    }
}

data class VisualStage(val title: String, val detail: String)

fun visualStages(category: String, topic: String): List<VisualStage> {
    val lower = category.lowercase()
    return when {
        lower.contains("web") -> listOf(
            VisualStage("Entry point", "Find where ${topic.lowercase()} enters this browser or API feature."),
            VisualStage("Trust decision", "Trace how the application checks identity, input, and access for ${topic.lowercase()}."),
            VisualStage("Affected component", "Follow ${topic.lowercase()} to the server, browser, API, or data store that handles it."),
            VisualStage("Proof and control", "Record the specific behavior, then apply the control that closes this ${topic.lowercase()} path.")
        )
        lower.contains("network") || lower.contains("wireless") -> listOf(
            VisualStage("Asset and signal", "Identify the host or wireless device where ${topic.lowercase()} is observed."),
            VisualStage("Traffic path", "Trace how ${topic.lowercase()} crosses links, access points, and network controls."),
            VisualStage("Service boundary", "Confirm which endpoint or protocol is actually affected by ${topic.lowercase()}."),
            VisualStage("Contain and verify", "Use a scoped check, then select segmentation, filtering, or encryption for this path.")
        )
        lower.contains("recon") || lower.contains("tools") -> listOf(
            VisualStage("Allowed question", "Define what ${topic.lowercase()} should answer and which targets are approved."),
            VisualStage("Collect a signal", "Choose a proportionate source or tool to observe ${topic.lowercase()}."),
            VisualStage("Corroborate", "Check the ${topic.lowercase()} result against a second reliable source or manual evidence."),
            VisualStage("Explain limits", "Report what ${topic.lowercase()} establishes, what it cannot prove, and the next safe step.")
        )
        lower.contains("identity") || lower.contains("cloud") -> listOf(
            VisualStage("Principal", "Identify which user, service, or workload interacts with ${topic.lowercase()}."),
            VisualStage("Policy boundary", "Trace the exact role or configuration rule that governs ${topic.lowercase()}."),
            VisualStage("Resource decision", "Check what the protected cloud resource permits in this ${topic.lowercase()} scenario."),
            VisualStage("Guardrail", "Narrow access, reduce exposure, and retain an audit trail for ${topic.lowercase()}.")
        )
        lower.contains("threat") -> listOf(
            VisualStage("Signal", "See what event or indicator raises a concern about ${topic.lowercase()}."),
            VisualStage("Context", "Correlate the ${topic.lowercase()} signal with identity, host, time, and related behavior."),
            VisualStage("Decision", "Validate evidence before assigning scope and severity to ${topic.lowercase()}."),
            VisualStage("Response", "Choose the safe containment, recovery, or prevention step for ${topic.lowercase()}.")
        )
        lower.contains("report") || lower.contains("risk") -> listOf(
            VisualStage("Finding or decision", "State exactly what ${topic.lowercase()} describes and which asset or stakeholder it concerns."),
            VisualStage("Evidence and context", "Connect ${topic.lowercase()} to reproducible evidence, scope, and business context."),
            VisualStage("Impact and priority", "Explain the consequence and uncertainty behind this ${topic.lowercase()} assessment."),
            VisualStage("Action and follow-up", "Name the owner, practical remediation for ${topic.lowercase()}, and retest or review criteria.")
        )
        lower.contains("cryptography") || lower.contains("appsec") -> listOf(
            VisualStage("Data and purpose", "Identify what ${topic.lowercase()} is meant to protect and from whom."),
            VisualStage("Key or code boundary", "Trace the algorithm, key, or application context involved in ${topic.lowercase()}."),
            VisualStage("Use and failure", "Check how ${topic.lowercase()} is configured, validated, and handled when something fails."),
            VisualStage("Safe implementation", "Use vetted libraries, sound defaults, and an authorized check focused on ${topic.lowercase()}.")
        )
        lower.contains("mobile") -> listOf(
            VisualStage("App entry", "Locate the app component or permission connected to ${topic.lowercase()}."),
            VisualStage("Device boundary", "Trace how ${topic.lowercase()} interacts with local storage, OS services, or another app."),
            VisualStage("Network and backend", "Follow any ${topic.lowercase()} data sent to the server and its trust decisions."),
            VisualStage("Protect the lifecycle", "Apply platform controls and verify ${topic.lowercase()} on a test device and build.")
        )
        lower.contains("systems") || lower.contains("endpoint") -> listOf(
            VisualStage("Process or host", "Identify the endpoint state or process where ${topic.lowercase()} occurs."),
            VisualStage("Privilege boundary", "Trace what rights ${topic.lowercase()} can cross and which account is involved."),
            VisualStage("Observable behavior", "Use system evidence to verify ${topic.lowercase()} and its actual impact."),
            VisualStage("Harden and monitor", "Reduce privilege, apply the relevant system control, and monitor ${topic.lowercase()}.")
        )
        lower.contains("engineering") -> listOf(
            VisualStage("Design choice", "Find where ${topic.lowercase()} enters the system lifecycle."),
            VisualStage("Build or runtime", "Trace how ${topic.lowercase()} is configured, tested, or deployed."),
            VisualStage("Failure signal", "Identify evidence that ${topic.lowercase()} is missing or behaving unexpectedly."),
            VisualStage("Feedback loop", "Add a preventive check, monitor its result, and retest ${topic.lowercase()} after change.")
        )
        lower.contains("foundations") -> listOf(
            VisualStage("Assessment goal", "Clarify which decision ${topic.lowercase()} should support."),
            VisualStage("Scope and method", "Place ${topic.lowercase()} within the authorized assessment boundary."),
            VisualStage("Evidence and impact", "Connect ${topic.lowercase()} to a verified observation and realistic consequence."),
            VisualStage("Actionable result", "Describe the fix and what a safe retest should prove for ${topic.lowercase()}.")
        )
        else -> listOf(
            VisualStage("Where it appears", "Locate ${topic.lowercase()} in the system, process, or assessment lifecycle."),
            VisualStage("What connects", "Trace the people, data, components, and trust boundary involved in ${topic.lowercase()}."),
            VisualStage("How to know", "Identify observable evidence that confirms or rules out ${topic.lowercase()} without guessing."),
            VisualStage("What changes", "Choose a proportionate control for ${topic.lowercase()} and define how its fix will be retested.")
        )
    }
}
