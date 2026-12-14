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
        key.contains("cross-site scripting") || key == "xss" -> "Escape at Output. Encode data for the exact browser context."
        key == "csrf" -> "Token proves intent: require a valid anti-CSRF token for state changes."
        key == "idor" -> "An Object ID is not Access Rights. Authorize every object request."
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
        category.contains("Web") -> "Input → Trust boundary → Output: validate and encode at the right layer."
        category.contains("Network") -> "Asset → Path → Service → Control: follow the traffic end to end."
        category.contains("Cloud") -> "Identity, exposure, configuration: check all three cloud risk surfaces."
        else -> "Context → Evidence → Impact: explain what it is, prove it, then prioritize it."
    }
}

data class VisualStage(val title: String, val detail: String)

fun visualStages(category: String, topic: String): List<VisualStage> {
    val lower = category.lowercase()
    return when {
        lower.contains("web") -> listOf(
            VisualStage("Input", "A browser or API client sends data."),
            VisualStage("Trust boundary", "The application validates and authorizes the request."),
            VisualStage("Processing", "A server, browser, or data store handles the input."),
            VisualStage("Control", "Safe validation, encoding, and least privilege block abuse.")
        )
        lower.contains("network") || lower.contains("wireless") -> listOf(
            VisualStage("Source", "A host or wireless client starts communication."),
            VisualStage("Path", "Routers, access points, and controls carry the traffic."),
            VisualStage("Service", "The destination exposes a protocol or application."),
            VisualStage("Defense", "Segmentation, encryption, and filtering limit exposure.")
        )
        lower.contains("recon") || lower.contains("tools") -> listOf(
            VisualStage("Scope", "Confirm the approved targets and permitted techniques."),
            VisualStage("Discover", "Collect signals using an appropriate tool or source."),
            VisualStage("Verify", "Corroborate the observation manually and safely."),
            VisualStage("Report", "Record evidence, impact, and a practical next step.")
        )
        lower.contains("identity") || lower.contains("cloud") -> listOf(
            VisualStage("Identity", "A user, service, or workload requests access."),
            VisualStage("Policy", "Roles and rules decide what that identity may do."),
            VisualStage("Resource", "The protected system evaluates the request."),
            VisualStage("Guardrail", "Least privilege and audit logs constrain and track access.")
        )
        lower.contains("threat") -> listOf(
            VisualStage("Signal", "An event or indicator appears in telemetry."),
            VisualStage("Context", "Analysts correlate time, host, identity, and behavior."),
            VisualStage("Decision", "Validated evidence determines severity and scope."),
            VisualStage("Response", "Containment and recovery follow the incident plan.")
        )
        else -> listOf(
            VisualStage("Scope", "Identify the asset and the authorized boundary."),
            VisualStage("Observe", "Look for the behavior or condition related to $topic."),
            VisualStage("Evidence", "Verify the result and record only what is needed."),
            VisualStage("Improve", "Apply a control, then retest to confirm the fix.")
        )
    }
}
