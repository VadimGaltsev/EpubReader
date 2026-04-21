package eu.senla.e_pubreader.di.factories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import javax.inject.Inject
import javax.inject.Provider

class ViewModelDaggerFactory @Inject constructor(
    val viewModelCreators: Map<Class<out ViewModel>, @JvmSuppressWildcards Provider<ViewModel>>
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel = viewModelCreators[modelClass]?.let {
            val vm = it.get()
            if (modelClass.isAssignableFrom(vm.javaClass)) {
                vm
            } else {
                throw IllegalStateException("Wrong key class for ${vm::class.simpleName}")
            }
        }
            ?: viewModelCreators.entries.firstOrNull {
                modelClass.isAssignableFrom(it.key)
            }?.value?.get()
            ?: throw IllegalStateException("Could not find a ViewModel for this key ${modelClass.simpleName}")
        return viewModel as T
    }
}