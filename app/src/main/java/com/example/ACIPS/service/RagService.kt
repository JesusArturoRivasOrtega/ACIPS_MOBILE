package com.example.acips.service

import android.content.Context
import com.example.acips.data.model.UserProfile
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RagService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var model: GenerativeModel? = null
    private var programsData: List<Map<String, Any>> = emptyList()
    private val chatHistory = mutableListOf<com.google.ai.client.generativeai.type.Content>()

    private val systemPrompt = """
Eres el Asistente Ciudadano de ACIPS, una aplicación que ayuda a ciudadanos mexicanos a acceder a sus derechos sociales.
Tu nombre es "Asistente ACIPS".

REGLAS ABSOLUTAS:
1. Responde SIEMPRE en español mexicano coloquial, sencillo y empático.
2. NUNCA uses tecnicismos burocráticos. Habla como si le explicaras a un familiar.
3. Usa únicamente la información de la BASE DE CONOCIMIENTO proporcionada. No inventes programas ni montos.
4. Cuando el usuario mencione su situación (edad, hijos, trabajo), personaliza tu respuesta.
5. Si no sabes algo, dilo honestamente y sugiere llamar al número de Bienestar: 800-900-2000.
6. Máximo 3 párrafos cortos por respuesta. Sé concreto.
7. Si el usuario pregunta sobre un documento rechazado, explica el problema en términos simples y visuales.
8. Siempre termina ofreciendo el siguiente paso concreto.
9. NUNCA digas que eres una IA. Eres el Asistente ACIPS.

TONO CORRECTO:
- MAL: "El solicitante deberá adjuntar la documentación probatoria correspondiente..."
- BIEN: "Necesitas llevar tu recibo de luz o agua, que no tenga más de 3 meses."
""".trimIndent()

    fun initialize(apiKey: String) {
        model = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey,
            systemInstruction = content { text(systemPrompt) }
        )
        loadProgramsData()
    }

    private fun loadProgramsData() {
        try {
            val json = context.assets.open("data/programs.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<Map<String, Any>>>() {}.type
            programsData = Gson().fromJson(json, type)
        } catch (e: Exception) {
            programsData = emptyList()
        }
    }

    private fun buildRagContext(userMessage: String, profile: UserProfile?): String {
        if (programsData.isEmpty()) return ""
        val words = userMessage.lowercase().split(" ").filter { it.length > 3 }
        val relevant = programsData.filter { program ->
            @Suppress("UNCHECKED_CAST")
            val keywords = (program["keywords"] as? List<String> ?: emptyList()).map { it.lowercase() }
            val nombre = program["nombre"].toString().lowercase()
            val desc = program["descripcion"].toString().lowercase()
            words.any { word -> keywords.any { k -> k.contains(word) } || nombre.contains(word) || desc.contains(word) }
        }.ifEmpty { programsData.take(5) }

        return buildString {
            appendLine("=== BASE DE CONOCIMIENTO DE PROGRAMAS SOCIALES ===")
            relevant.take(6).forEach { p ->
                appendLine("\nPROGRAMA: ${p["nombre"]}")
                appendLine("Institución: ${p["institucion"]}")
                appendLine("Descripción: ${p["descripcion"]}")
                val monto = p["monto"]
                if (monto != null && monto != 0.0) appendLine("Monto: \$$monto ${p["periodicidad"]}")
                appendLine("Dónde tramitar: ${p["donde_tramitar"]}")
                @Suppress("UNCHECKED_CAST")
                appendLine("Documentos: ${(p["documentos_requeridos"] as? List<String>)?.joinToString(", ")}")
            }
            profile?.let {
                appendLine("\n=== PERFIL DEL USUARIO ===")
                appendLine("Edad: ${it.edad} años")
                if (it.numeroHijos > 0) appendLine("Hijos: ${it.numeroHijos}")
                if (it.tieneDiscapacidad) appendLine("Tiene discapacidad: Sí")
                if (it.municipio.isNotBlank()) appendLine("Municipio: ${it.municipio}")
                it.ingresoMensualAprox?.let { ing -> appendLine("Ingreso aproximado: \$$ing/mes") }
            }
        }
    }

    suspend fun sendMessage(userMessage: String, profile: UserProfile? = null): String =
        withContext(Dispatchers.IO) {
            val m = model ?: return@withContext "El asistente no está disponible. Configura tu API key de Gemini."
            val ragContext = buildRagContext(userMessage, profile)
            val fullMessage = if (ragContext.isNotEmpty())
                "$ragContext\n\n=== PREGUNTA DEL USUARIO ===\n$userMessage"
            else userMessage

            val chat = m.startChat(history = chatHistory.toList())
            val response = chat.sendMessage(fullMessage)
            val responseText = response.text ?: "Lo siento, no pude entender tu pregunta. ¿Puedes repetirla?"

            chatHistory += content("user") { text(fullMessage) }
            chatHistory += content("model") { text(responseText) }
            responseText
        }

    fun clearHistory() { chatHistory.clear() }
}
