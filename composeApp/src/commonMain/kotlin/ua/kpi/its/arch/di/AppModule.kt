package ua.kpi.its.arch.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ua.kpi.its.arch.data.InMemorySalaryRepository
import ua.kpi.its.arch.data.SalaryRepository
import ua.kpi.its.arch.edit.EditViewModel
import ua.kpi.its.arch.result.ResultViewModel

/**
 * Реєстрація залежностей. Якщо зміните конструктор ViewModel, оновіть цей модуль.
 */
val appModule = module {
    single<SalaryRepository> { InMemorySalaryRepository() }
    viewModelOf(::EditViewModel)
    viewModel { (salary: Double) ->
        ResultViewModel(repository = get(), salary = salary)
    }
}
