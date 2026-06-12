package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiService
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IOPsychViewModel(application: Application) : AndroidViewModel(application) {

    private val database = IOPsychDatabase.getInstance(application)
    private val repository = IOPsychRepository(database.ioPsychDao)

    // --- State Observables ---
    val projects: StateFlow<List<Project>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentProjectId = MutableStateFlow<Int?>(null)
    val currentProjectId: StateFlow<Int?> = _currentProjectId.asStateFlow()

    val currentProject: StateFlow<Project?> = _currentProjectId
        .flatMapLatest { id ->
            if (id != null) {
                flow<Project?> { emit(repository.getProjectById(id)) }
            } else {
                flowOf<Project?>(null)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val jobProfile: StateFlow<JobProfile?> = _currentProjectId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getJobProfileByProject(id)
            } else {
                flowOf<JobProfile?>(null)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val employees: StateFlow<List<Employee>> = _currentProjectId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getEmployeesByProject(id)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedEmployeeId = MutableStateFlow<Int?>(null)
    val selectedEmployeeId: StateFlow<Int?> = _selectedEmployeeId.asStateFlow()

    val selectedEmployee: StateFlow<Employee?> = _selectedEmployeeId
        .flatMapLatest { id ->
            if (id != null) {
                flow<Employee?> { emit(repository.getEmployeeById(id)) }
            } else {
                flowOf<Employee?>(null)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val psychTests: StateFlow<List<PsychTest>> = repository.allPsychTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flow representing the current test questions
    private val _activeTestId = MutableStateFlow<String?>(null)
    val activeTestId: StateFlow<String?> = _activeTestId.asStateFlow()

    val activeQuestions: StateFlow<List<TestQuestion>> = _activeTestId
        .flatMapLatest { testId ->
            if (testId != null) {
                repository.getQuestionsByTest(testId)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected employee answers
    val selectedEmployeeAnswers: StateFlow<List<Answer>> = _selectedEmployeeId
        .flatMapLatest { empId ->
            if (empId != null) {
                repository.getAnswersByEmployee(empId)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All test questions (to perform global calculations)
    val allQuestions: StateFlow<List<TestQuestion>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected employee narrative text analysis records
    val employeeTextAnalyses: StateFlow<List<TextAnalysis>> = _selectedEmployeeId
        .flatMapLatest { empId ->
            if (empId != null) {
                repository.getTextAnalysesByEmployee(empId)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Text analysis loading state
    private val _isAnalyzingText = MutableStateFlow(false)
    val isAnalyzingText: StateFlow<Boolean> = _isAnalyzingText.asStateFlow()

    // --- Actions/Mutations ---

    fun selectProject(projectId: Int) {
        _currentProjectId.value = projectId
        _selectedEmployeeId.value = null // clear employee when switching project
        _activeTestId.value = null
    }

    fun selectEmployee(employeeId: Int) {
        _selectedEmployeeId.value = employeeId
    }

    fun clearEmployeeSelection() {
        _selectedEmployeeId.value = null
    }

    fun selectTest(testId: String?) {
        _activeTestId.value = testId
    }

    fun createProject(name: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val projectId = repository.insertProject(
                Project(name = name, description = description, createdDate = dateStr)
            )
            // Auto select new project
            _currentProjectId.value = projectId
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProject(project)
            if (_currentProjectId.value == project.id) {
                _currentProjectId.value = null
                _selectedEmployeeId.value = null
            }
        }
    }

    fun saveJobProfile(
        jobTitle: String,
        duties: String,
        requiredSkills: String,
        workConditions: String,
        workInteractions: String,
        jobPressures: String,
        successIndicators: String,
        targetExtraversion: Float,
        targetConscientiousness: Float,
        targetNeuroticism: Float,
        targetAgreeableness: Float,
        targetOpenness: Float,
        targetResilience: Float,
        targetMaxBurnout: Float,
        targetMaxStress: Float
    ) {
        val projId = _currentProjectId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val jobProfile = JobProfile(
                projectId = projId,
                jobTitle = jobTitle,
                duties = duties,
                requiredSkills = requiredSkills,
                workConditions = workConditions,
                workInteractions = workInteractions,
                jobPressures = jobPressures,
                successIndicators = successIndicators,
                targetExtraversion = targetExtraversion,
                targetConscientiousness = targetConscientiousness,
                targetNeuroticism = targetNeuroticism,
                targetAgreeableness = targetAgreeableness,
                targetOpenness = targetOpenness,
                targetResilience = targetResilience,
                targetMaxBurnout = targetMaxBurnout,
                targetMaxStress = targetMaxStress
            )
            repository.insertOrUpdateJobProfile(jobProfile)
        }
    }

    fun registerEmployee(
        fullName: String,
        gender: String,
        age: Int,
        education: String,
        roleTitle: String
    ) {
        val projId = _currentProjectId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val empId = repository.insertEmployee(
                Employee(
                    projectId = projId,
                    fullName = fullName,
                    gender = gender,
                    age = age,
                    education = education,
                    roleTitle = roleTitle
                )
            )
            // Auto select the newly created employee
            _selectedEmployeeId.value = empId
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteEmployee(employee)
            if (_selectedEmployeeId.value == employee.id) {
                _selectedEmployeeId.value = null
            }
        }
    }

    fun submitAnswers(testId: String, answerMap: Map<Int, Int>) {
        val employeeId = _selectedEmployeeId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val answersToSave = answerMap.map { (qId, optionVal) ->
                Answer(
                    employeeId = employeeId,
                    questionId = qId,
                    selectedOptionValue = optionVal
                )
            }
            repository.saveAnswers(answersToSave, employeeId, testId)
        }
    }

    fun submitTextAnalysis(narrativeText: String, onComplete: () -> Unit) {
        val employeeId = _selectedEmployeeId.value ?: return
        if (narrativeText.isBlank()) return

        _isAnalyzingText.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Call actual direct REST API implementation
                val result = GeminiService.analyzeWorkNarrative(narrativeText)
                
                val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
                val dateStr = sdf.format(Date())
                
                repository.insertTextAnalysis(
                    TextAnalysis(
                        employeeId = employeeId,
                        narrativeText = narrativeText,
                        analysisResultText = result,
                        dateTime = dateStr
                    )
                )
                viewModelScope.launch(Dispatchers.Main) {
                    onComplete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isAnalyzingText.value = false
            }
        }
    }

    // Dynamic modular testing extension: Create a custom questionnaire dynamically!
    fun createCustomTest(
        testId: String,
        title: String,
        description: String,
        questions: List<Triple<String, String, Int>> // questionText, dimension, gradingRule
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Create the psychological test header
            repository.insertPsychTest(
                PsychTest(id = testId, title = title, description = description, isCustom = true)
            )
            // 2. Insert questions
            for (q in questions) {
                repository.insertTestQuestion(
                    TestQuestion(
                        testId = testId,
                        questionText = q.first,
                        dimension = q.second,
                        gradingRule = q.third
                    )
                )
            }
        }
    }
    
    fun deleteCustomTest(test: PsychTest) {
        viewModelScope.launch(Dispatchers.IO) {
            if (test.isCustom) {
                repository.deletePsychTest(test)
            }
        }
    }
}

// ViewModelFactory helper to cleanly handle constructor injection in Compose
class IOPsychViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IOPsychViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IOPsychViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
