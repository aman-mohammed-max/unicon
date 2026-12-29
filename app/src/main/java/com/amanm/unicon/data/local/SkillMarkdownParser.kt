package com.amanm.unicon.data.local

data class ParsedSkillImport(
    val name: String,
    val description: String,
    val instructions: String,
    val sourceLabel: String,
    val sizeBytes: Int
)

object SkillMarkdownParser {
    private const val MAX_BYTES = 64 * 1024

    fun parse(
        rawContent: String,
        fileName: String,
        sourceLabel: String
    ): Result<ParsedSkillImport> {
        val bytes = rawContent.toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty() || rawContent.isBlank()) {
            return Result.failure(IllegalArgumentException("The selected file is empty."))
        }
        if (bytes.size > MAX_BYTES) {
            return Result.failure(IllegalArgumentException("Skill files must be 64 KB or smaller."))
        }
        val lowerName = fileName.lowercase()
        if (lowerName.contains('.') && !lowerName.endsWith(".md") && !lowerName.endsWith(".markdown") && !lowerName.endsWith(".txt")) {
            return Result.failure(IllegalArgumentException("Unsupported format. Choose a .md or .txt Markdown skill file."))
        }

        val lines = rawContent.lines()
        var title: String? = null
        var description: String? = null
        val bodyLines = mutableListOf<String>()

        var idx = 0
        // Optional YAML frontmatter
        if (lines.firstOrNull()?.trim() == "---") {
            idx = 1
            while (idx < lines.size && lines[idx].trim() != "---") {
                val line = lines[idx]
                val colon = line.indexOf(':')
                if (colon > 0) {
                    val key = line.substring(0, colon).trim().lowercase()
                    val value = line.substring(colon + 1).trim().trim('"', '\'')
                    when (key) {
                        "name", "title" -> if (title == null && value.isNotBlank()) title = value
                        "description", "summary" -> if (description == null && value.isNotBlank()) description = value
                    }
                }
                idx++
            }
            if (idx < lines.size && lines[idx].trim() == "---") idx++
        }

        while (idx < lines.size) {
            val line = lines[idx]
            val trimmed = line.trim()
            if (title == null && trimmed.startsWith("#")) {
                title = trimmed.trimStart('#').trim()
            } else {
                bodyLines += line
            }
            idx++
        }

        val instructions = bodyLines.joinToString("\n").trim().ifBlank { rawContent.trim() }
        val resolvedName = title?.takeIf { it.isNotBlank() }
            ?: fileName.substringBeforeLast('.').replace('-', ' ').replace('_', ' ')
                .replaceFirstChar { it.uppercase() }.ifBlank { "Imported skill" }
        val resolvedDescription = description?.takeIf { it.isNotBlank() }
            ?: instructions.lineSequence().firstOrNull { it.isNotBlank() }?.take(60)
            ?: "Imported style guidance"

        return Result.success(
            ParsedSkillImport(
                name = resolvedName,
                description = resolvedDescription,
                instructions = instructions,
                sourceLabel = sourceLabel,
                sizeBytes = bytes.size
            )
        )
    }
}
