package com.example.ui

import com.example.data.Answer
import com.example.data.JobProfile
import com.example.data.TestQuestion
import kotlin.math.abs

// Data class to represent the calculated scores of an employee
data class EmployeePsychProfile(
    val employeeId: Int,
    val fullName: String,
    
    // Normalized dimensions (0.0 to 100.0)
    val extraversion: Float = 0f,
    val conscientiousness: Float = 0f,
    val neuroticism: Float = 0f,
    val agreeableness: Float = 0f,
    val openness: Float = 0f,
    
    val resilience: Float = 0f,
    val burnout: Float = 0f,
    val stress: Float = 0f,
    val compatibility: Float = 0f,
    val conflictTension: Float = 0f,
    val socialSkills: Float = 0f,
    
    // Status indicators
    val hasCompletedAll: Boolean = false
)

object PsychologyCalculator {

    fun calculateProfile(
        employeeId: Int,
        fullName: String,
        questions: List<TestQuestion>,
        answers: List<Answer>
    ): EmployeePsychProfile {
        if (answers.isEmpty()) {
            return EmployeePsychProfile(employeeId, fullName, hasCompletedAll = false)
        }

        // Map question ID to its answer
        val answerMap = answers.associateBy { it.questionId }
        
        // Group questions by testId
        val questionsByTest = questions.groupBy { it.testId }

        // 1. Big Five (BIG_FIVE) - range of answer values is usually 1 to 5
        val bfQuestions = questionsByTest["BIG_FIVE"] ?: emptyList()
        val bfScores = calculateDimensions(bfQuestions, answerMap, minVal = 1, maxVal = 5)
        
        val extraversion = bfScores["برون‌گرایی"] ?: 50f
        val agreeableness = bfScores["توافق‌پذیری"] ?: 50f
        val conscientiousness = bfScores["مسئولیت‌پذیری"] ?: 50f
        val neuroticism = bfScores["روان‌رنجورخویی"] ?: 50f
        val openness = bfScores["گشودگی"] ?: 50f

        // 2. CD_RISC - range is 0 to 4
        val resilienceQuestions = questionsByTest["CD_RISC"] ?: emptyList()
        val resilienceScores = calculateDimensions(resilienceQuestions, answerMap, minVal = 0, maxVal = 4)
        val resilience = resilienceScores.values.firstOrNull() ?: 50f

        // 3. MBI - range is 0 to 6 (but standard in our mock is 0 to 4 for simplicity)
        val mbiQuestions = questionsByTest["MBI"] ?: emptyList()
        val mbiScores = calculateDimensions(mbiQuestions, answerMap, minVal = 0, maxVal = 4)
        val ee = mbiScores["خستگی عاطفی"] ?: 40f
        val dp = mbiScores["مسخ شخصیت"] ?: 30f
        val pa = mbiScores["عملکرد فردی"] ?: 30f // Notice reversed is handled, but let's take average
        val burnout = (ee + dp + (100f - pa)) / 3f

        // 4. HSE_STRESS - range is 1 to 5 (or 0 to 4)
        val hseQuestions = questionsByTest["HSE_STRESS"] ?: emptyList()
        val hseScores = calculateDimensions(hseQuestions, answerMap, minVal = 1, maxVal = 5)
        val demands = hseScores["حجم کار"] ?: 50f
        val control = hseScores["کنترل و استقلال"] ?: 50f
        val support = hseScores["حمایت سازمانی"] ?: 50f
        val stress = (demands + (100f - control) + (100f - support)) / 3f

        // 5. JOB_COMPAT
        val compatQuestions = questionsByTest["JOB_COMPAT"] ?: emptyList()
        val compatScores = calculateDimensions(compatQuestions, answerMap, minVal = 1, maxVal = 5)
        val compatibility = compatScores.values.average().toFloat().takeIf { !it.isNaN() } ?: 50f

        // 6. ORG_CONFLICT
        val conflictQuestions = questionsByTest["ORG_CONFLICT"] ?: emptyList()
        val conflictScores = calculateDimensions(conflictQuestions, answerMap, minVal = 1, maxVal = 5)
        val socialSkills = conflictScores["مهارت‌های اجتماعی"] ?: 50f
        val tension = conflictScores["تنش‌های بین‌فردی"] ?: 50f
        val conflictTension = tension

        val completedTestsCount = questionsByTest.keys.count { testId ->
            val testQIds = questionsByTest[testId]?.map { it.id } ?: emptyList()
            testQIds.isNotEmpty() && testQIds.all { qId -> answerMap.containsKey(qId) }
        }

        return EmployeePsychProfile(
            employeeId = employeeId,
            fullName = fullName,
            extraversion = extraversion,
            agreeableness = agreeableness,
            conscientiousness = conscientiousness,
            neuroticism = neuroticism,
            openness = openness,
            resilience = resilience,
            burnout = burnout,
            stress = stress,
            compatibility = compatibility,
            conflictTension = conflictTension,
            socialSkills = socialSkills,
            hasCompletedAll = completedTestsCount >= 3 // Completed at least 3 standard questionnaires
        )
    }

    private fun calculateDimensions(
        questions: List<TestQuestion>,
        answerMap: Map<Int, Answer>,
        minVal: Int,
        maxVal: Int
    ): Map<String, Float> {
        val scoreByDimension = mutableMapOf<String, MutableList<Float>>()
        
        for (q in questions) {
            val ans = answerMap[q.id] ?: continue
            val raw = ans.selectedOptionValue
            
            // Adjust for grading rule (-1 = reverse scored)
            val computedScore = if (q.gradingRule == -1) {
                (maxVal + minVal) - raw
            } else {
                raw
            }
            
            // Normalize to 0 - 100 percentage
            val range = (maxVal - minVal).toFloat()
            val normalized = if (range > 0) {
                ((computedScore - minVal).toFloat() / range) * 100f
            } else {
                computedScore.toFloat() * 100f
            }
            
            scoreByDimension.getOrPut(q.dimension) { mutableListOf() }.add(normalized)
        }
        
        return scoreByDimension.mapValues { (_, scores) ->
            scores.average().toFloat()
        }
    }

    fun calculateJobFit(profile: EmployeePsychProfile, jobProfile: JobProfile?): Float {
        if (jobProfile == null || !profile.hasCompletedAll) return 0f

        // Personality congruence (40% weight)
        val extDiff = abs(profile.extraversion - jobProfile.targetExtraversion)
        val conDiff = abs(profile.conscientiousness - jobProfile.targetConscientiousness)
        val neuDiff = abs(profile.neuroticism - jobProfile.targetNeuroticism)
        val agrDiff = abs(profile.agreeableness - jobProfile.targetAgreeableness)
        val opeDiff = abs(profile.openness - jobProfile.targetOpenness)
        
        val personalityCongruence = 100f - (extDiff + conDiff + neuDiff + agrDiff + opeDiff) / 5f

        // Resilience (20% weight) - person's resilience must be equal/higher than target, else penalty
        val resilienceFit = if (profile.resilience >= jobProfile.targetResilience) {
            100f
        } else {
            100f - (jobProfile.targetResilience - profile.resilience)
        }

        // Stress capacity (20% weight) - person's current stress should be under target maximum stress
        val stressBuffer = if (profile.stress <= jobProfile.targetMaxStress) {
            100f
        } else {
            100f - (profile.stress - jobProfile.targetMaxStress)
        }

        // Burnout threshold (20% weight) - person's current burnout should be under target maximum burnout
        val burnoutBuffer = if (profile.burnout <= jobProfile.targetMaxBurnout) {
            100f
        } else {
            100f - (profile.burnout - jobProfile.targetMaxBurnout)
        }

        val totalFit = (personalityCongruence * 0.4f) + 
                       (resilienceFit * 0.2f) + 
                       (stressBuffer * 0.2f) + 
                       (burnoutBuffer * 0.2f)

        return totalFit.coerceIn(0f, 100f)
    }

    fun generateInterpretation(profile: EmployeePsychProfile, jobFit: Float): String {
        val s = StringBuilder()
        s.append("ارزیابی تخصصی روانشناسی سازمانی:\n\n")
        
        // Fit review
        if (jobFit >= 75f) {
            s.append("🎯 شاخص تناسب شغل: ممتاز (${jobFit.toInt()}%).\n" +
                    "این داوطلب انطباق فوق‌العاده‌ای با الزامات پروفایل شغل نشان می‌دهد. ویژگی‌های عاطفی و رفتاری وی کاملاً با چالش‌ها و نیروهای پویای این شغل هماهنگ است.\n\n")
        } else if (jobFit >= 55f) {
            s.append("⚖️ شاخص تناسب شغل: متوسط رو به بالا (${jobFit.toInt()}%).\n" +
                    "داوطلب توان غلبه بر چالش‌ها را دارد اما نیاز به برخی تعدیل‌های محیطی، آموزش مهارت‌های کنترل تنش و حمایت‌های تیمی برای کارآیی حداکثری دارد.\n\n")
        } else {
            s.append("⚠️ شاخص تناسب شغل: شکننده (${jobFit.toInt()}%).\n" +
                    "محیط یا الزامات کار فیزیکی ممکن است فشارهایی فراتر از آستانه فرسودگی فعلی داوطلب تحمیل کند. مداخله در قالب بازطراحی مجدد وظایف توصیه جدی می‌شود.\n\n")
        }

        // Stress / Burnout indicators
        if (profile.burnout > 60f || profile.stress > 60f) {
            s.append("🚨 هشدار فرسودگی/استرس بالا:\n" +
                    "سطح پاسخ‌های تنش‌زای متقابل شخص بالا است. پیشنهاد می‌شود ساعات استراحت شناور افزایش یافته و جلسات مداخله شناختی-رفتاری سازماندهی گردد.\n\n")
        } else {
            s.append("✅ وضعیت فرسودگی/استرس روانی:\n" +
                    "کارمند تعادل و ثبات عاطفی قابل قبولی را تحت فشارهای فعلی گزارش کرده است.\n\n")
        }

        // Resilience level
        if (profile.resilience >= 70f) {
            s.append("🛡️ ظرفیت تاب‌آوری بالا:\n" +
                    "داوطلب توان خودبازیابی سریعی دارد و تغییرات ناگهانی سازمانی را گامی برای رشد شخصی قلمداد می‌کند.\n")
        } else {
            s.append("📉 نیاز به تقویت تاب‌آوری روانی:\n" +
                    "پیشنهاد می‌شود داوطلب در کارگاه‌های روانشناختی دانشگاه شهید چمران اهواز جهت ارتقای تاب‌آوری و سبک‌های جرات‌ورزی مجهز گردد.\n")
        }

        return s.toString()
    }
}
