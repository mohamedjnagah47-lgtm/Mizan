package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MizanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MizanRepository

    // Current page selection
    private val _currentTab = MutableStateFlow(MizanTab.ADVISOR)
    val currentTab: StateFlow<MizanTab> = _currentTab.asStateFlow()

    // --- Tab 1: AI Legal Advisor Chat ---
    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _currentResponse = MutableStateFlow<String?>(null)
    val currentResponse: StateFlow<String?> = _currentResponse.asStateFlow()

    // Consultation History Flow from DB
    val consultationHistory: StateFlow<List<LegalConsultation>>

    // --- Tab 2: Legal Templates (Contracts / Memos / Lawsuits) ---
    private val _selectedCategory = MutableStateFlow("عقود")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedTemplate = MutableStateFlow<LegalTemplate?>(null)
    val selectedTemplate: StateFlow<LegalTemplate?> = _selectedTemplate.asStateFlow()

    private val _editorText = MutableStateFlow("")
    val editorText: StateFlow<String> = _editorText.asStateFlow()

    private val _templateToastMessage = MutableStateFlow<String?>(null)
    val templateToastMessage: StateFlow<String?> = _templateToastMessage.asStateFlow()

    // Db records of saved edit drafts
    val savedDrafts: StateFlow<List<SavedTemplate>>

    // --- Tab 3: Legal Procedures ---
    private val _selectedProcedure = MutableStateFlow<LegalProcedure?>(null)
    val selectedProcedure: StateFlow<LegalProcedure?> = _selectedProcedure.asStateFlow()

    // --- Tab 4: Legal Translation ---
    private val _translationInput = MutableStateFlow("")
    val translationInput: StateFlow<String> = _translationInput.asStateFlow()

    private val _translationOutput = MutableStateFlow<String?>(null)
    val translationOutput: StateFlow<String?> = _translationOutput.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _translationDirection = MutableStateFlow("ar_to_en") // "ar_to_en" or "en_to_ar"
    val translationDirection: StateFlow<String> = _translationDirection.asStateFlow()

    private val _searchTranslationQuery = MutableStateFlow("")
    val searchTranslationQuery: StateFlow<String> = _searchTranslationQuery.asStateFlow()

    init {
        val database = MizanDatabase.getDatabase(application)
        val dao = database.mizanDao()
        repository = MizanRepository(dao)

        consultationHistory = repository.allConsultations
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        savedDrafts = repository.savedTemplates
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // Tab Switcher
    fun selectTab(tab: MizanTab) {
        _currentTab.value = tab
    }

    // --- Advisor Actions ---
    fun updateChatInput(text: String) {
        _chatInput.value = text
    }

    fun askAdvisor() {
        val prompt = _chatInput.value.trim()
        if (prompt.isEmpty()) return

        viewModelScope.launch {
            _isChatLoading.value = true
            _currentResponse.value = null
            
            val response = repository.askLegalAI(prompt)
            _currentResponse.value = response
            _isChatLoading.value = false
            // Clear input on successful advisor activation
            _chatInput.value = ""
        }
    }

    fun clearAdvisorHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _currentResponse.value = null
        }
    }

    fun selectHistoryItem(item: LegalConsultation) {
        _currentResponse.value = item.answer
        // Also switch to chat view input if they want
        _chatInput.value = item.question
    }

    // --- Template Actions ---
    fun setCategory(category: String) {
        _selectedCategory.value = category
        _selectedTemplate.value = null
    }

    fun selectTemplate(template: LegalTemplate) {
        _selectedTemplate.value = template
        _editorText.value = template.defaultContent
        
        // Check if there is a saved DB draft already to restore customized content
        viewModelScope.launch {
            val dbDraft = repository.getTemplate(template.key)
            if (dbDraft != null) {
                _editorText.value = dbDraft.content
            }
        }
    }

    fun closeTemplateEditor() {
        _selectedTemplate.value = null
        _editorText.value = ""
    }

    fun updateEditorText(text: String) {
        _editorText.value = text
    }

    fun saveTemplateDraft() {
        val temp = _selectedTemplate.value ?: return
        viewModelScope.launch {
            val draft = SavedTemplate(
                templateKey = temp.key,
                title = temp.title,
                category = temp.category,
                content = _editorText.value,
                isCustomized = true,
                lastUpdated = System.currentTimeMillis()
            )
            repository.saveOrUpdateTemplate(draft)
            showTemplateToast("تم حفظ المسودة بنجاح في ميزان!")
        }
    }

    fun resetTemplateToDefault() {
        val temp = _selectedTemplate.value ?: return
        viewModelScope.launch {
            repository.deleteTemplate(temp.key)
            _editorText.value = temp.defaultContent
            showTemplateToast("تمت استعادة الصياغة النموذجية العادية.")
        }
    }

    private fun showTemplateToast(msg: String) {
        _templateToastMessage.value = msg
    }

    fun clearTemplateToast() {
        _templateToastMessage.value = null
    }

    // --- Procedure Actions ---
    fun selectProcedure(proc: LegalProcedure?) {
        _selectedProcedure.value = proc
    }

    // --- Translation Actions ---
    fun updateTranslationInput(text: String) {
        _translationInput.value = text
    }

    fun setTranslationDirection(dir: String) {
        _translationDirection.value = dir
        _translationOutput.value = null
    }

    fun translateAIDirectly() {
        val text = _translationInput.value.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _isTranslating.value = true
            _translationOutput.value = null
            val res = repository.translateLegalText(text, _translationDirection.value)
            _translationOutput.value = res
            _isTranslating.value = false
        }
    }

    fun updateSearchTranslationQuery(query: String) {
        _searchTranslationQuery.value = query
    }

    fun getFilteredTranslations(): List<LegalTermTranslation> {
        val q = _searchTranslationQuery.value.trim().lowercase()
        if (q.isEmpty()) return LegalPresets.translations
        return LegalPresets.translations.filter {
            it.arabic.contains(q, ignoreCase = true) ||
            it.english.contains(q, ignoreCase = true) ||
            it.explanation.contains(q, ignoreCase = true)
        }
    }
}

enum class MizanTab {
    ADVISOR,     // الاستشارة الذكية
    TEMPLATES,   // النماذج والعقود
    PROCEDURES,  // الإجراءات المصرية
    TRANSLATE    // المترجم القانوني
}
