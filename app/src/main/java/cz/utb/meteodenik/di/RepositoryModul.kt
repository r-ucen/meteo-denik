package cz.utb.meteodenik.di

import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.data.nastaveni.NastaveniUloziste
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModul {        // abstract class, protože @Binds nemá tělo

    /** Že se za rozhraním skrývá právě tato implementace, je řečeno na jediném místě. */
    @Binds
    @Singleton
    abstract fun vazMeteoRepository(impl: MeteoRepositoryImpl): MeteoRepository

    @Binds
    @Singleton
    abstract fun vazNastaveni(impl: NastaveniUloziste): Nastaveni
}
