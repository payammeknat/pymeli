package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request/Response Models using Moshi ---

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GenerateContentRequest(
    val contents: List<Content>
)

data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

object GeminiService {
    suspend fun analyzeWorkNarrative(narrative: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback content-based simulation in case of configured placeholder
            return generateLocalAnalysisFallback(narrative)
        }

        val prompt = """
            به عنوان یک متخصص برجسته روانشناسی صنعتی و سازمانی (I/O Psychology) پژوهشی، متن زیر را که شرح یک مشکل، تعارض یا تجربه کاری توسط کارمند است به دقت تحلیل کنید:
            "$narrative"
            
            لطفاً یک گزارش تخصصی، علمی و آکادمیک در ۵ بخش زیر به زبان فارسی تولید کنید:
            
            ۱. خلاصه و ریشه‌یابی بنیادی عارضه: (خلاصه‌ای از ماهیت دغدغه شخص و ریشه‌یابی مشکلات در ساختار کار)
            ۲. ارزیابی عوارض (استرس، فرسودگی شغلی، کاهش سازگاری و تعارض): (تحلیل روان‌شناختی وضعیت شخص مکتوب‌کننده)
            ۳. پیشنهادهای بهبود تاب‌آوری فردی: (راهکارهای روانشناسی افزاینده تاب‌آوری برای خود فرد)
            ۴. توصیه‌های پسا‌مداخله‌ای سازمان (کنترل تعارض و بهبود سازگاری): (چه کارهایی مدیریت باید برای رفع تعارضات ساختاری انجام دهد)
            ۵. نتیجه‌گیری تشخیصی نهایی.
            
            سطر اول گزارش با عنوان «گزارش تحلیلی روان‌شناختی هوش مصنوعی چمران» شروع شود.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "خطا: خروجی تهی از مدل هوش مصنوعی دریافت شد."
        } catch (e: Exception) {
            "خطا در ارتباط با وب‌سرویس هوش مصنوعی: ${e.localizedMessage}\n\n" +
                    generateLocalAnalysisFallback(narrative)
        }
    }

    private fun generateLocalAnalysisFallback(narrative: String): String {
        // High quality rule-based psychological analysis fallback
        val hasStress = narrative.contains("استرس") || narrative.contains("فشار") || narrative.contains("نگران") || narrative.contains("اضطراب")
        val hasConflict = narrative.contains("دعوا") || narrative.contains("تعارض") || narrative.contains("بحث") || narrative.contains("همکار") || narrative.contains("مدیر")
        val hasBurnout = narrative.contains("فرسودگی") || narrative.contains("خسته") || narrative.contains("انرژی") || narrative.contains("بریدم")

        val sb = StringBuilder()
        sb.append("گزارش تحلیلی روان‌شناختی بومی (مدل کمکی چمران) - [عدم پیکربندی کلید اصلی API]\n\n")
        sb.append("۱. خلاصه و ریشه‌یابی عوارض:\n")
        sb.append("بررسی تحلیل محتوای اولیه نشان می‌دهد مشکلات مراجع مربوط به شرایط محیط کار، ساختار وظایف و روابط بین‌فردی سازمانی است.\n\n")

        sb.append("۲. ارزیابی شاخص‌های روان‌شناختی:\n")
        if (hasStress) {
            sb.append("- سطح استرس شغلی: بالا متمایل به فرساینده. نشانه‌هایی از فشار شدید کار ارائه‌شده مکرر است.\n")
        } else {
            sb.append("- سطح استرس شغلی: در محدوده متوسط سازگار.\n")
        }
        if (hasConflict) {
            sb.append("- تعارضات بین‌فردی: چالش جدی در لایه ارتباط عمودی یا افقی در تیم کاری مشهود است.\n")
        } else {
            sb.append("- تعارضات بین‌فردی: عدم مشاهده تضاد بین‌فردی حاد در روایت.\n")
        }
        if (hasBurnout) {
            sb.append("- فرسودگی شغلی: نشانگر اضطرار فرسودگی (خستگی عاطفی شدید).\n")
        } else {
            sb.append("- فرسودگی شغلی: در مرحله اولیه یا خفیف.\n")
        }

        sb.append("\n۳. پیشنهادهای بهبود تاب‌آوری فردی:\n")
        sb.append("- تمرین خودتنظیمی هیجانی و استراحت‌های ساختاریافته بین چرخه‌های کار تکراری.\n")
        sb.append("- آموزش مهارت‌های جرات‌ورزی اجتماعی و مذاکره برای بازتنظیم مرزهای کاری.\n\n")

        sb.append("۴. توصیه‌های مداخله‌ای به مدیران و سازمان:\n")
        sb.append("- بازطراحی غنی‌سازی شغل (Job Enrichment) برای کاهش بارهای موازی مسئولیت.\n")
        sb.append("- ایجاد کانال‌های امن بازخورد و مدیریت مشارکتی برای کاهش ابهام نقش.\n")
        sb.append("- برگزاری جلسات کوچینگ گروهی با هدایت اساتید محترم دانشگاه شهید چمران اهواز جهت بازیابی توان تیم.\n\n")

        sb.append("۵. نتیجه‌گیری نهایی:\n")
        sb.append("بیمار/کارمند مستعد بهبود سریع با تعدیل پارامترهای شغلی و ارتقاء مهارت‌های ارتباطی است.")

        return sb.toString()
    }
}
