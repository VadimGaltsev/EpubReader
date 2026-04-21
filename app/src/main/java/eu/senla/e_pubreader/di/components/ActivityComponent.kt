package eu.senla.e_pubreader.di.components

import android.content.Context
import dagger.BindsInstance
import dagger.Component
import eu.senla.e_pubreader.MainActivity
import eu.senla.e_pubreader.di.modules.DataModule
import eu.senla.e_pubreader.di.modules.DomainModule
import eu.senla.e_pubreader.di.modules.ViewModelModule
import javax.inject.Singleton


@Singleton
@Component(modules = [ViewModelModule::class, DataModule::class, DomainModule::class])
interface ActivityComponent {

    @Component.Builder
    interface Builder {

        @BindsInstance
        fun bindContext(context: Context): Builder
        fun build(): ActivityComponent
    }

    fun inject(activityComponent: MainActivity)
}