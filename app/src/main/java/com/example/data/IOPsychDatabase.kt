package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface IOPsychDao {
    // --- Projects ---
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Int): Project?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Update
    suspend fun updateProject(project: Project)

    @Delete
    suspend fun deleteProject(project: Project)

    // --- Job Profiles ---
    @Query("SELECT * FROM job_profiles WHERE projectId = :projectId LIMIT 1")
    fun getJobProfileByProject(projectId: Int): Flow<JobProfile?>

    @Query("SELECT * FROM job_profiles WHERE projectId = :projectId LIMIT 1")
    suspend fun getJobProfileByProjectSync(projectId: Int): JobProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobProfile(jobProfile: JobProfile): Long

    @Update
    suspend fun updateJobProfile(jobProfile: JobProfile)

    // --- Employees ---
    @Query("SELECT * FROM employees WHERE projectId = :projectId ORDER BY id DESC")
    fun getEmployeesByProject(projectId: Int): Flow<List<Employee>>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Int): Employee?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee): Long

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    // --- Psych Tests ---
    @Query("SELECT * FROM psych_tests")
    fun getAllPsychTests(): Flow<List<PsychTest>>

    @Query("SELECT * FROM psych_tests WHERE id = :id")
    suspend fun getPsychTestById(id: String): PsychTest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPsychTest(test: PsychTest)

    @Delete
    suspend fun deletePsychTest(test: PsychTest)

    // --- Test Questions ---
    @Query("SELECT * FROM test_questions ORDER BY id ASC")
    fun getAllQuestions(): Flow<List<TestQuestion>>

    @Query("SELECT * FROM test_questions WHERE testId = :testId ORDER BY id ASC")
    fun getQuestionsByTest(testId: String): Flow<List<TestQuestion>>

    @Query("SELECT * FROM test_questions WHERE testId = :testId ORDER BY id ASC")
    suspend fun getQuestionsByTestSync(testId: String): List<TestQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestQuestion(question: TestQuestion): Long

    @Delete
    suspend fun deleteTestQuestion(question: TestQuestion)

    // --- Answers ---
    @Query("SELECT * FROM answers WHERE employeeId = :employeeId")
    fun getAnswersByEmployee(employeeId: Int): Flow<List<Answer>>

    @Query("SELECT * FROM answers WHERE employeeId = :employeeId")
    suspend fun getAnswersByEmployeeSync(employeeId: Int): List<Answer>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswer(answer: Answer): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<Answer>)

    @Query("DELETE FROM answers WHERE employeeId = :employeeId AND questionId IN (SELECT id FROM test_questions WHERE testId = :testId)")
    suspend fun deleteAnswersByTestAndEmployee(employeeId: Int, testId: String)

    // --- Text Analysis ---
    @Query("SELECT * FROM text_analyses WHERE employeeId = :employeeId ORDER BY id DESC")
    fun getTextAnalysesByEmployee(employeeId: Int): Flow<List<TextAnalysis>>

    @Query("SELECT * FROM text_analyses ORDER BY id DESC")
    fun getAllTextAnalyses(): Flow<List<TextAnalysis>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTextAnalysis(analysis: TextAnalysis): Long
}

@Database(
    entities = [
        Project::class,
        JobProfile::class,
        Employee::class,
        PsychTest::class,
        TestQuestion::class,
        Answer::class,
        TextAnalysis::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IOPsychDatabase : RoomDatabase() {
    abstract val ioPsychDao: IOPsychDao

    companion object {
        @Volatile
        private var INSTANCE: IOPsychDatabase? = null

        fun getInstance(context: Context): IOPsychDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    IOPsychDatabase::class.java,
                    "io_psych_connect_db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Prepopulate default psychological tests and dimensions
                        prepopulateStaticData(context)
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        private fun prepopulateStaticData(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(context)
                val dao = database.ioPsychDao

                // Check if already populated
                if (dao.getPsychTestById("BIG_FIVE") == null) {
                    // 1. Big Five (BIG_FIVE)
                    dao.insertPsychTest(
                        PsychTest(
                            id = "BIG_FIVE",
                            title = "آزمون شخصیت پنج عاملی (Big Five)",
                            description = "سنجش ۵ بعد بنیادی شخصیت: روان‌رنجورخویی، برون‌گرایی، گشودگی، توافق‌پذیری و مسئولیت‌پذیری."
                        )
                    )
                    // Insert Big Five questions
                    listOf(
                        TestQuestion(testId = "BIG_FIVE", questionText = "من معمولاً مرکز توجه در جمع‌ها هستم و معاشرت پرانرژی ایجاد می‌کنم.", dimension = "برون‌گرایی", gradingRule = 1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من با دیگران احساس همدردی صمیمانه دارم و به راحتی با شرایط موافقت می‌کنم.", dimension = "توافق‌پذیری", gradingRule = 1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من کارهای محوله را با دقت، نظم بالا و بر اساس برنامه زمان‌بندی انجام می‌دهم.", dimension = "مسئولیت‌پذیری", gradingRule = 1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من به راحتی دچار اضطراب، تنش و نگرانی عاطفی می‌شوم.", dimension = "روان‌رنجورخویی", gradingRule = -1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من به ایده‌ها، تخیلات هنری و تجربه‌های جدید علاقه بسیار زیادی دارم.", dimension = "گشودگی", gradingRule = 1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "تمایل دارم در خلوت خودم باشم و کمتر در کارهای گروهی پر سر و صدا شرکت کنم.", dimension = "برون‌گرایی", gradingRule = -1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من گاهی نسبت به احساسات یا نیازهای دیگران بی‌اعتنا هستم یا از خودم مخالفت شدید نشان می‌دهم.", dimension = "توافق‌پذیری", gradingRule = -1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من گرایش دارم کارها را به تعویق بیندازم یا نظم زیادی به خرج ندهم.", dimension = "مسئولیت‌پذیری", gradingRule = -1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من حتی در بحران‌ها عاطفی و تنش‌ها آرامش درونی و تعادل خود را به خوبی حفظ می‌کنم.", dimension = "روان‌رنجورخویی", gradingRule = 1),
                        TestQuestion(testId = "BIG_FIVE", questionText = "من از کارهای سنتی و تکراری لذت بیشتری می‌برم تا کشف نظریات مدرن و جدید.", dimension = "گشودگی", gradingRule = -1)
                    ).forEach { dao.insertTestQuestion(it) }

                    // 2. Connor-Davidson Resilience Scale (CD_RISC)
                    dao.insertPsychTest(
                        PsychTest(
                            id = "CD_RISC",
                            title = "مقیاس تاب‌آوری کانر-دیویدسون (CD-RISC)",
                            description = "سنجش توانایی فرد برای مقابله با استرس، بازگشت به حالت طبیعی پس از مشکلات و تاب‌آوری روانی."
                        )
                    )
                    listOf(
                        TestQuestion(testId = "CD_RISC", questionText = "من قادر هستم خود را به راحتی با تغییرات ناخواسته و ناگهانی محیط زندگی یا کار سازگار کنم.", dimension = "سازگاری عاطفی", gradingRule = 1),
                        TestQuestion(testId = "CD_RISC", questionText = "در مواجهه با موانع جدی و ناکامی‌ها، سریع دلسرد و ناامید نمی‌شوم و راه دیگری می‌یابم.", dimension = "تمرکز و پشتکار", gradingRule = 1),
                        TestQuestion(testId = "CD_RISC", questionText = "باور دارم که مقابله با مشکلات و تنش‌های کاری در نهایت مرا قوی‌تر می‌کند.", dimension = "رشد فردی", gradingRule = 1),
                        TestQuestion(testId = "CD_RISC", questionText = "من معمولاً پس از تحمل سختی‌ها یا تجربه‌های فرساینده کاری سریعاً بازیابی روانی می‌شوم.", dimension = "خودباوری روانی", gradingRule = 1),
                        TestQuestion(testId = "CD_RISC", questionText = "تحت هر نوع فشار روحی شدید، تمرکز عقلانی و توان تصمیم‌گیری منطقی خود را حفظ می‌کنم.", dimension = "کنترل استرس", gradingRule = 1)
                    ).forEach { dao.insertTestQuestion(it) }

                    // 3. Maslach Burnout Inventory (MBI)
                    dao.insertPsychTest(
                        PsychTest(
                            id = "MBI",
                            title = "پرسشنامه فرسودگی شغلی ماسلاچ (MBI)",
                            description = "ارزیابی میزان فرسودگی شغلی در سه بعد: خستگی عاطفی، مسخ شخصیت و کاهش موفقیت فردی."
                        )
                    )
                    listOf(
                        TestQuestion(testId = "MBI", questionText = "در پایان یک روز کاری شدید، کاملاً احساس تهی شدن عاطفی، بی‌رمقی و خستگی مفرط دارم.", dimension = "خستگی عاطفی", gradingRule = 1),
                        TestQuestion(testId = "MBI", questionText = "گاهی احساس می‌کنم با همکاران یا مراجعانم با خونسردی مفرط و مثل یک شیء یا بی‌تفاوت برخورد می‌کنم.", dimension = "مسخ شخصیت", gradingRule = 1),
                        TestQuestion(testId = "MBI", questionText = "احساس می‌کنم فعالیت‌های کاری من بیهوده است و کارآیی مثبت و مفیدی برای سازمانم ندارم.", dimension = "کاهش عملکرد", gradingRule = 1),
                        TestQuestion(testId = "MBI", questionText = "کار مداوم و حل مسائل دیگران فشار مداوم روحی و عاطفی سنگینی به من تحمیل می‌کند.", dimension = "خستگی عاطفی", gradingRule = 1),
                        TestQuestion(testId = "MBI", questionText = "دیگر واقعاً برای من اهمیت چندانی ندارد که کارم چه تاثیری بر سرنوشت دیگر همکاران دارد.", dimension = "مسخ شخصیت", gradingRule = 1),
                        TestQuestion(testId = "MBI", questionText = "من به راحتی می‌توانم یک رابطه صمیمی و پر انرژی کاری ایجاد کنم و خود را فرد موفقی می‌دانم.", dimension = "عملکرد فردی", gradingRule = -1)
                    ).forEach { dao.insertTestQuestion(it) }

                    // 4. HSE Work Stress Scale
                    dao.insertPsychTest(
                        PsychTest(
                            id = "HSE_STRESS",
                            title = "مقیاس استرس شغلی استاندارد HSE",
                            description = "ارزیابی استرس ناشی از شرایط فیزیکی، حجم کار، نقش شغلی، حمایت‌ها و روابط سازمانی."
                        )
                    )
                    listOf(
                        TestQuestion(testId = "HSE_STRESS", questionText = "من زمان کافی برای انجام کامل همه‌ی وظایف تعیین‌شده‌ی شغلی‌ام را در طول روز ندارم.", dimension = "حجم کار", gradingRule = 1),
                        TestQuestion(testId = "HSE_STRESS", questionText = "من از آزادی تفویض‌شده برای انتخاب نحوه‌ی انجام کارهایم برخوردار هستم.", dimension = "کنترل و استقلال", gradingRule = -1),
                        TestQuestion(testId = "HSE_STRESS", questionText = "سرپرستان و همکارانم در حل مشکلات فنی و عاطفی کار به من بازخوردهای حمایتی بالایی ارائه می‌دهند.", dimension = "حمایت سازمانی", gradingRule = -1),
                        TestQuestion(testId = "HSE_STRESS", questionText = "در روابط کاری، گاهی با تنش، رفتارهای ناعادلانه یا برخوردهای تند کلامی مواجه می‌شوم.", dimension = "روابط تیمی", gradingRule = 1),
                        TestQuestion(testId = "HSE_STRESS", questionText = "من به وضوح و دقیقا می‌دانم چه مسئولیت‌ها و انتظاراتی در نقش شغلی من وجود دارد.", dimension = "شفافیت نقش", gradingRule = -1),
                        TestQuestion(testId = "HSE_STRESS", questionText = "هنگام تغییرات کلان سازمانی، مدیریت نظرات و مشارکت سازنده ما کارکنان را جویا می‌شود.", dimension = "مدیریت تغییرات", gradingRule = -1)
                    ).forEach { dao.insertTestQuestion(it) }

                    // 5. Job Compatibility Scale
                    dao.insertPsychTest(
                        PsychTest(
                            id = "JOB_COMPAT",
                            title = "آزمون سازگاری و تناسب شغلی",
                            description = "بررسی تطابق علایق شخصی، اهداف رشد و پتانسیل فردی با الزامات و محیط کار فیزیکی."
                        )
                    )
                    listOf(
                        TestQuestion(testId = "JOB_COMPAT", questionText = "مسئولیت‌ها و کارهایی که روزانه انجام می‌دهم کاملاً با مهارت‌ها و استعدادهای واقعی من جور است.", dimension = "تناسب مهارتی", gradingRule = 1),
                        TestQuestion(testId = "JOB_COMPAT", questionText = "فرهنگ سازمانی، اهداف و رویکرد اخلاقی این محل کار با نگرش فردی من همخوانی بالایی دارد.", dimension = "همسویی ارزش‌ها", gradingRule = 1),
                        TestQuestion(testId = "JOB_COMPAT", questionText = "ساعات کار و فشارهای این شغل تعادل مناسبی بین زندگی شخصی و کاری من برقرار کرده است.", dimension = "تعادل کار-زندگی", gradingRule = 1),
                        TestQuestion(testId = "JOB_COMPAT", questionText = "این موقعیت شغلی شرایط رشد و شکوفایی حرفه‌ای لازم برای برنامه‌های بلندمدتم را فراهم می‌سازد.", dimension = "رشد حرفه‌ای", gradingRule = 1)
                    ).forEach { dao.insertTestQuestion(it) }

                    // 6. Organizational Conflict Scale
                    dao.insertPsychTest(
                        PsychTest(
                            id = "ORG_CONFLICT",
                            title = "سنجش تعارض سازمانی و مهارت‌های اجتماعی",
                            description = "مقیاس بررسی فرآیندهای تعارض بین‌فردی در سازمان و مهارت‌های مقابله کلامی و همکاری."
                        )
                    )
                    listOf(
                        TestQuestion(testId = "ORG_CONFLICT", questionText = "در صورت بروز تفاوت سلیقه، کار خود را با گفتگو و تعامل حل می‌کنم تا بحث و لجبازی بیهوده کار.", dimension = "مهارت مذاکره", gradingRule = 1),
                        TestQuestion(testId = "ORG_CONFLICT", questionText = "در مواجهه با دیدگاه‌های کلامی مخالف در جلسات کاری، سریع عصبانی شده یا حالت تهاجمی می‌گیرم.", dimension = "برانگیختگی تعارض", gradingRule = -1),
                        TestQuestion(testId = "ORG_CONFLICT", questionText = "من مهارت کافی برای گوش دادن همدلانه به درددل‌ها یا پیشنهادات کاری همکارانم نشان می‌دهم.", dimension = "مهارت‌های اجتماعی", gradingRule = 1),
                        TestQuestion(testId = "ORG_CONFLICT", questionText = "رقابت‌های غیرسازنده و تعارضات پنهانی در بخش ما به وضوح مانع همکاری تیمی اثربخش می‌شود.", dimension = "تنش‌های بین‌فردی", gradingRule = -1)
                    ).forEach { dao.insertTestQuestion(it) }
                }
            }
        }
    }
}
