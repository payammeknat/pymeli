package com.example.data

import kotlinx.coroutines.flow.Flow

class IOPsychRepository(private val dao: IOPsychDao) {

    // --- Projects ---
    val allProjects: Flow<List<Project>> = dao.getAllProjects()

    suspend fun getProjectById(id: Int): Project? = dao.getProjectById(id)

    suspend fun insertProject(project: Project): Int {
        return dao.insertProject(project).toInt()
    }

    suspend fun updateProject(project: Project) {
        dao.updateProject(project)
    }

    suspend fun deleteProject(project: Project) {
        dao.deleteProject(project)
    }

    // --- Job Profiles ---
    fun getJobProfileByProject(projectId: Int): Flow<JobProfile?> = dao.getJobProfileByProject(projectId)

    suspend fun getJobProfileByProjectSync(projectId: Int): JobProfile? = dao.getJobProfileByProjectSync(projectId)

    suspend fun insertOrUpdateJobProfile(jobProfile: JobProfile): Int {
        val existing = dao.getJobProfileByProjectSync(jobProfile.projectId)
        return if (existing == null) {
            dao.insertJobProfile(jobProfile).toInt()
        } else {
            val updated = jobProfile.copy(id = existing.id)
            dao.updateJobProfile(updated)
            existing.id
        }
    }

    // --- Employees ---
    fun getEmployeesByProject(projectId: Int): Flow<List<Employee>> = dao.getEmployeesByProject(projectId)

    suspend fun getEmployeeById(id: Int): Employee? = dao.getEmployeeById(id)

    suspend fun insertEmployee(employee: Employee): Int {
        return dao.insertEmployee(employee).toInt()
    }

    suspend fun deleteEmployee(employee: Employee) {
        dao.deleteEmployee(employee)
    }

    // --- Psych Tests ---
    val allPsychTests: Flow<List<PsychTest>> = dao.getAllPsychTests()

    suspend fun getPsychTestById(id: String): PsychTest? = dao.getPsychTestById(id)

    suspend fun insertPsychTest(test: PsychTest) = dao.insertPsychTest(test)

    suspend fun deletePsychTest(test: PsychTest) = dao.deletePsychTest(test)

    // --- Test Questions ---
    val allQuestions: Flow<List<TestQuestion>> = dao.getAllQuestions()

    fun getQuestionsByTest(testId: String): Flow<List<TestQuestion>> = dao.getQuestionsByTest(testId)

    suspend fun getQuestionsByTestSync(testId: String): List<TestQuestion> = dao.getQuestionsByTestSync(testId)

    suspend fun insertTestQuestion(question: TestQuestion): Int {
        return dao.insertTestQuestion(question).toInt()
    }

    suspend fun deleteTestQuestion(question: TestQuestion) = dao.deleteTestQuestion(question)

    // --- Answers ---
    fun getAnswersByEmployee(employeeId: Int): Flow<List<Answer>> = dao.getAnswersByEmployee(employeeId)

    suspend fun getAnswersByEmployeeSync(employeeId: Int): List<Answer> = dao.getAnswersByEmployeeSync(employeeId)

    suspend fun insertAnswer(answer: Answer): Int {
        return dao.insertAnswer(answer).toInt()
    }

    suspend fun saveAnswers(answers: List<Answer>, employeeId: Int, testId: String) {
        // First delete previous answers for this test and employee to allow re-taking
        dao.deleteAnswersByTestAndEmployee(employeeId, testId)
        dao.insertAnswers(answers)
    }

    // --- Text Analysis ---
    fun getTextAnalysesByEmployee(employeeId: Int): Flow<List<TextAnalysis>> = dao.getTextAnalysesByEmployee(employeeId)

    val allTextAnalyses: Flow<List<TextAnalysis>> = dao.getAllTextAnalyses()

    suspend fun insertTextAnalysis(analysis: TextAnalysis): Int {
        return dao.insertTextAnalysis(analysis).toInt()
    }
}
