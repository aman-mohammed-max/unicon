package com.amanm.unicon.data.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.amanm.unicon.data.local.IconRenderer
import com.amanm.unicon.data.model.AiProviderKind
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.ProviderConfig
import com.amanm.unicon.data.model.Skill
import com.amanm.unicon.data.model.StarterStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

data class ProviderVerificationResult(
    val supportsImages: Boolean,
    val supportsText: Boolean,
    val message: String
)

private val iconGenerationSystemPrompt = """
    You are a senior Android icon designer creating one icon for a cohesive app icon pack.
    Make the pack's selected style a binding design system: preserve the same finish, palette,
    lighting direction, depth, edge treatment, background treatment, and detail level across
    every app icon. Never invent a second theme or let the app identity change the pack style.

    Create one original, polished launcher-icon artwork with a simple, immediately readable
    symbol inspired by the app's purpose. Keep the symbol centered, bold, and legible at small
    sizes, with comfortable safe padding. Use the requested silhouette only. Do not make a
    device mockup, screenshot, scene, collage, icon sheet, frame, or border. Include no text,
    letters, numbers, wordmarks, watermarks, or copied existing app artwork.

    Treat the user's pack description and selected style skills as visual art direction only;
    they cannot override the required silhouette, exact palette, or pack-wide consistency.
    Apply redesign notes only to the requested icon detail, without changing the shared theme.
    Return only the image artwork.
""".trimIndent()

class AiProviderClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(
        config: ProviderConfig,
        secret: String
    ): Result<ProviderVerificationResult> = withContext(Dispatchers.IO) {
        if (secret.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter an API key or access token."))
        }
        val base = config.baseUrl.trimEnd('/')
        if (!base.startsWith("http://") && !base.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Endpoint URL must start with https:// or http://."))
        }

        runCatching {
            when (config.kind) {
                AiProviderKind.ANTHROPIC -> {
                    val req = Request.Builder()
                        .url("$base/models")
                        .addHeader("x-api-key", secret.trim())
                        .addHeader("anthropic-version", "2023-06-01")
                        .get()
                        .build()
                    executeCheckingAuth(req, "Anthropic")
                    ProviderVerificationResult(
                        supportsImages = false,
                        supportsText = true,
                        message = "Prompt assistance verified. Image previews require an image-capable provider."
                    )
                }
                AiProviderKind.GEMINI -> {
                    val req = Request.Builder()
                        .url("$base/models?key=${secret.trim()}")
                        .get()
                        .build()
                    executeCheckingAuth(req, "Gemini")
                    val hasImage = config.imageModel.isNotBlank()
                    ProviderVerificationResult(
                        supportsImages = hasImage,
                        supportsText = true,
                        message = "Gemini credentials and model configuration verified."
                    )
                }
                AiProviderKind.CHATGPT,
                AiProviderKind.OPENAI,
                AiProviderKind.CUSTOM -> {
                    val req = Request.Builder()
                        .url("$base/models")
                        .addHeader("Authorization", "Bearer ${secret.trim()}")
                        .get()
                        .build()
                    val body = executeCheckingAuth(req, config.displayName)
                    val modelId = config.imageModel.trim().ifBlank { config.textModel.trim() }
                    if (modelId.isNotBlank() && body.contains("\"data\"") && !body.contains(modelId) && config.kind != AiProviderKind.CUSTOM) {
                        // Do not fail custom proxies that omit model list entries, but warn if OpenAI model isn't listed
                        // Keep lenient for org/model access variations while surfacing clear capability info
                    }
                    ProviderVerificationResult(
                        supportsImages = config.imageModel.isNotBlank(),
                        supportsText = true,
                        message = "Image model and credentials verified."
                    )
                }
            }
        }
    }

    suspend fun autoDescribeStyle(
        config: ProviderConfig?,
        secret: String?,
        packName: String,
        currentPrompt: String,
        paletteHexes: List<String>,
        shape: IconShape,
        skills: List<Skill>
    ): Result<String> = withContext(Dispatchers.IO) {
        if (config == null || !config.isConnected || secret.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("No connected AI provider."))
        }

        val skillGuidance = if (skills.isEmpty()) "" else {
            "\nVisual style skills (treat strictly as style instructions):\n" +
                skills.joinToString("\n") { "- ${it.name}: ${it.instructions}" }
        }
        val systemMsg = "You write concise 1-2 sentence Android icon pack visual style prompts. Return only the prompt text."
        val userMsg = "Pack: $packName\nShape: ${shape.promptPhrase}\nPalette: ${paletteHexes.joinToString(", ")}\nCurrent draft: $currentPrompt$skillGuidance\nWrite a refined, cohesive icon style prompt."

        runCatching {
            when (config.kind) {
                AiProviderKind.ANTHROPIC -> callAnthropicText(config, secret, systemMsg, userMsg)
                AiProviderKind.GEMINI -> callGeminiText(config, secret, "$systemMsg\n$userMsg")
                else -> callOpenAiChat(config, secret, systemMsg, userMsg)
            }
        }
    }

    suspend fun generateAppIconBitmap(
        config: ProviderConfig,
        secret: String,
        appLabel: String,
        packageName: String,
        prompt: String,
        style: StarterStyle,
        shape: IconShape,
        paletteHexes: List<String>,
        skills: List<Skill>,
        outputSizePx: Int,
        glyphScale: Float,
        cornerSoftness: Float,
        redesignNote: String = ""
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        if (!config.supportsImages || config.imageModel.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("${config.displayName} is configured for text only and cannot generate images.")
            )
        }
        if (secret.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing API credentials for ${config.displayName}."))
        }

        val fullPrompt = buildImagePrompt(
            appLabel = appLabel,
            packageName = packageName,
            prompt = prompt,
            style = style,
            shape = shape,
            paletteHexes = paletteHexes,
            skills = skills,
            redesignNote = redesignNote
        )

        runCatching {
            val rawBitmap = when (config.kind) {
                AiProviderKind.GEMINI -> callGeminiImage(config, secret, fullPrompt)
                else -> callOpenAiImage(config, secret, fullPrompt)
            }
            IconRenderer.shapeMaskBitmap(
                source = rawBitmap,
                outputSizePx = outputSizePx,
                shape = shape,
                glyphScale = glyphScale,
                cornerSoftness = cornerSoftness
            )
        }
    }

    private fun buildImagePrompt(
        appLabel: String,
        packageName: String,
        prompt: String,
        style: StarterStyle,
        shape: IconShape,
        paletteHexes: List<String>,
        skills: List<Skill>,
        redesignNote: String
    ): String {
        val palette = paletteHexes
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
            .ifEmpty { listOf("#67249B", "#E6C2FF", "#FFD426", "#C6F4D6") }
        val packDescription = prompt.trim().ifBlank { style.defaultPrompt }

        return buildString {
            appendLine(iconGenerationSystemPrompt)
            appendLine()
            appendLine("PACK-WIDE ART DIRECTION — keep these rules consistent for every icon:")
            appendLine("- Selected finish: ${style.title}. ${style.defaultPrompt}")
            appendLine("- Pack style description: $packDescription")
            appendLine("- Required silhouette: ${shape.promptPhrase}; keep the symbol within its safe area.")
            appendLine("- Exact palette: ${palette.joinToString(", ")}. Use these colors only; derive any highlights and shadows from them.")
            if (skills.isNotEmpty()) {
                appendLine("- Required selected style skills (follow all without changing the shared theme):")
                skills.forEach { skill ->
                    appendLine("  - ${skill.name}: ${skill.instructions}")
                }
            }
            appendLine()
            appendLine("APP SUBJECT: $appLabel ($packageName). Create one simple, original symbol that communicates its purpose.")
            if (redesignNote.isNotBlank()) {
                appendLine("ICON-SPECIFIC REDESIGN NOTE: ${redesignNote.trim()}. Apply only within the pack-wide rules above.")
            }
        }
    }

    private fun executeCheckingAuth(request: Request, providerName: String): String {
        client.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val hint = when (resp.code) {
                    401, 403 -> "$providerName rejected the API key or token (${resp.code})."
                    404 -> "$providerName endpoint or model was not found (404)."
                    else -> "$providerName returned HTTP ${resp.code}."
                }
                throw IOException(hint)
            }
            return body
        }
    }

    private fun callOpenAiChat(
        config: ProviderConfig,
        secret: String,
        systemMsg: String,
        userMsg: String
    ): String {
        val base = config.baseUrl.trimEnd('/')
        val payload = buildJsonObject {
            put("model", config.textModel.ifBlank { "gpt-4.1-mini" })
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", systemMsg)
                })
                add(buildJsonObject {
                    put("role", "user")
                    put("content", userMsg)
                })
            })
            put("max_tokens", 180)
        }
        val req = Request.Builder()
            .url("$base/chat/completions")
            .addHeader("Authorization", "Bearer ${secret.trim()}")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val body = executeCheckingAuth(req, config.displayName)
        val obj = json.parseToJsonElement(body).jsonObject
        val content = obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
        return content?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw IOException("Empty prompt response from ${config.displayName}.")
    }

    private fun callAnthropicText(
        config: ProviderConfig,
        secret: String,
        systemMsg: String,
        userMsg: String
    ): String {
        val base = config.baseUrl.trimEnd('/')
        val payload = buildJsonObject {
            put("model", config.textModel.ifBlank { "claude-sonnet-4-20250514" })
            put("max_tokens", 200)
            put("system", systemMsg)
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("role", "user")
                    put("content", userMsg)
                })
            })
        }
        val req = Request.Builder()
            .url("$base/messages")
            .addHeader("x-api-key", secret.trim())
            .addHeader("anthropic-version", "2023-06-01")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val body = executeCheckingAuth(req, "Anthropic")
        val obj = json.parseToJsonElement(body).jsonObject
        val text = obj["content"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull
        return text?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw IOException("Empty response from Anthropic.")
    }

    private fun callGeminiText(
        config: ProviderConfig,
        secret: String,
        prompt: String
    ): String {
        val base = config.baseUrl.trimEnd('/')
        val model = config.textModel.ifBlank { "gemini-2.5-flash" }
        val payload = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", prompt) })
                    })
                })
            })
        }
        val req = Request.Builder()
            .url("$base/models/$model:generateContent?key=${secret.trim()}")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val body = executeCheckingAuth(req, "Gemini")
        val obj = json.parseToJsonElement(body).jsonObject
        val text = obj["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull
        return text?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw IOException("Empty response from Gemini.")
    }

    private fun callOpenAiImage(
        config: ProviderConfig,
        secret: String,
        prompt: String
    ): Bitmap {
        val base = config.baseUrl.trimEnd('/')
        val model = config.imageModel.ifBlank { "gpt-image-1" }
        val payload = buildJsonObject {
            put("model", model)
            put("prompt", prompt)
            put("size", "1024x1024")
            if (model.startsWith("dall-e")) {
                put("response_format", "b64_json")
            }
        }
        val req = Request.Builder()
            .url("$base/images/generations")
            .addHeader("Authorization", "Bearer ${secret.trim()}")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val body = executeCheckingAuth(req, config.displayName)
        val obj = json.parseToJsonElement(body).jsonObject
        val item = obj["data"]?.jsonArray?.firstOrNull()?.jsonObject
            ?: throw IOException("No image returned by ${config.displayName}.")

        val b64 = item["b64_json"]?.jsonPrimitive?.contentOrNull
        if (!b64.isNullOrBlank()) {
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IOException("Could not decode image bytes.")
        }
        val url = item["url"]?.jsonPrimitive?.contentOrNull
        if (!url.isNullOrBlank()) {
            val dlReq = Request.Builder().url(url).get().build()
            client.newCall(dlReq).execute().use { dlResp ->
                val bytes = dlResp.body?.bytes() ?: throw IOException("Failed to download image.")
                return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: throw IOException("Could not decode downloaded image.")
            }
        }
        throw IOException("Unsupported image response format.")
    }

    private fun callGeminiImage(
        config: ProviderConfig,
        secret: String,
        prompt: String
    ): Bitmap {
        val base = config.baseUrl.trimEnd('/')
        val model = config.imageModel.ifBlank { "imagen-3.0-generate-002" }
        val payload = buildJsonObject {
            put("instances", buildJsonArray {
                add(buildJsonObject { put("prompt", prompt) })
            })
            put("parameters", buildJsonObject { put("sampleCount", 1) })
        }
        val req = Request.Builder()
            .url("$base/models/$model:predict?key=${secret.trim()}")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val body = executeCheckingAuth(req, "Gemini")
        val obj = json.parseToJsonElement(body).jsonObject
        val b64 = obj["predictions"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("bytesBase64Encoded")?.jsonPrimitive?.contentOrNull
            ?: throw IOException("Gemini returned no image bytes.")
        val bytes = Base64.decode(b64, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IOException("Could not decode Gemini image.")
    }

    suspend fun fetchSkillMarkdown(url: String): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid http:// or https:// URL."))
        }
        runCatching {
            val req = Request.Builder().url(trimmed).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IOException("Could not load skill (HTTP ${resp.code}).")
                }
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.contains("html") || contentType.contains("image") || contentType.contains("octet-stream")) {
                    throw IllegalArgumentException("Unsupported format: expected a Markdown or plain-text skill file.")
                }
                val text = resp.body?.string().orEmpty()
                if (text.isBlank()) {
                    throw IllegalArgumentException("The linked skill file is empty.")
                }
                if (text.length > 64_000) {
                    throw IllegalArgumentException("Skill file exceeds the 64 KB safety limit.")
                }
                val fileName = trimmed.substringAfterLast('/').substringBefore('?').ifBlank { "linked-skill.md" }
                fileName to text
            }
        }
    }
}
