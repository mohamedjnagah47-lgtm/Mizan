package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MizanRepository(private val mizanDao: MizanDao) {

    val allConsultations: Flow<List<LegalConsultation>> = mizanDao.getAllConsultations()
    val savedTemplates: Flow<List<SavedTemplate>> = mizanDao.getAllSavedTemplates()

    suspend fun insertConsultation(question: String, answer: String) = withContext(Dispatchers.IO) {
        mizanDao.insertConsultation(LegalConsultation(question = question, answer = answer))
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        mizanDao.clearAllConsultations()
    }

    suspend fun getTemplate(key: String): SavedTemplate? = withContext(Dispatchers.IO) {
        mizanDao.getTemplateByKey(key)
    }

    suspend fun saveOrUpdateTemplate(template: SavedTemplate) = withContext(Dispatchers.IO) {
        mizanDao.insertOrUpdateTemplate(template)
    }

    suspend fun deleteTemplate(key: String) = withContext(Dispatchers.IO) {
        mizanDao.deleteTemplateByKey(key)
    }

    /**
     * Queries the Gemini API with Egyptian Legal System parameters and instructions
     */
    suspend fun askLegalAI(question: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "خطأ: لم يتم ضبط مفتاح Gemini في لوحة التحكم (Secrets). يرجى إضافة GEMINI_API_KEY للعمل بشكل صحيح."
        }

        val systemInstructionText = """
            أنت مساعد ميزان (Mizan) - مستشار قانوني ذكي متخصص في القوانين المصرية. 
            أجب على سؤال المستخدم بلغة عربية سليمة ومهنية واضحة ورصينة وقانونية تليق بأرقى مكاتب المحاماة في مصر.
            القوانين التي تخضع لها استشارتك هي القوانين المصرية فقط (مثل القانون المدني المصري، قانون العقوبات، قانون الأحوال الشخصية، قانون العمل، قانون الشركات، قانون الإثبات، وغيرها من التشريعات المصرية ذات الصلة).
            - اذكر المواد القانونية المناسبة أينما تيسر لك ذلك لدعم إجابتك.
            - نظم إجابتك باستخدام نقاط واضحة وفصول مفسرة.
            - التزم بالحيادية والموضوعية والدقة الشديدة.
            - في نهاية كل إجابة، ألحق ملاحظة مهذبة ومختصرة تنوه بـ "أن هذه استشارة قانونية تجريبية مقدمة بالذكاء الاصطناعي لمساعدتك وينصح دائماً بعرض الأوراق على محامٍ مصري مختص."
        """.trimIndent()

        val req = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = question))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemInstructionText))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.4f
            )
        )

        try {
            val response = GeminiClient.apiService.generateContent(apiKey, req)
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrEmpty()) {
                // Save it to database history
                insertConsultation(question, reply)
                reply
            } else {
                "عذراً، لم أستطع استخلاص رد قانوني كافٍ من نظام الذكاء الاصطناعي. يرجى المحاولة مرة أخرى."
            }
        } catch (e: Exception) {
            "فشل الاتصال بالخادم الذكي لميزان. التفاصيل: ${e.localizedMessage ?: e.message}"
        }
    }

    /**
     * Translates and explains a legal sentence using Gemini API
     */
    suspend fun translateLegalText(text: String, direction: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "خطأ: لم يتم ضبط مفتاح Gemini في لوحة التحكم (Secrets)."
        }

        val prompt = if (direction == "ar_to_en") {
            "ترجم الجملة أو المصطلح القانوني المصري التالي من العربية إلى الإنجليزية ترجمة قانونية دقيقة، وقدم شرحاً مبسطاً باللغتين لمعنى المصطلح واستخدامه الشائع: \n \"$text\""
        } else {
            "Translate the following English legal sentence or phrase into professional Egyptian Arabic legal terminology, and provide a simple dual-language explanation of its meaning and context: \n \"$text\""
        }

        val systemInstructionText = "أنت مترجم قانوني مصري خبير ثنائي اللغة (عربي - إنجليزي). تترجم المصطلحات والعبارات القانونية بدقة شديدة وتقوم بشرح الفروقات اللفظية والقانونية بين الصياغات والمفاهيم المصرية والإنجليزية."

        val req = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstructionText))),
            generationConfig = GeminiGenerationConfig(temperature = 0.2f)
        )

        try {
            val response = GeminiClient.apiService.generateContent(apiKey, req)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "عذراً، لم تنجح الترجمة العكسية الذكية."
        } catch (e: Exception) {
            "فشل الاتصال بنظام الترجمة الذكي. تفاصيل الخطأ: ${e.message}"
        }
    }
}
