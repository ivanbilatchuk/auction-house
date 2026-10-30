package com.bilatchuk.auctionhouse.di

import com.bilatchuk.auctionhouse.data.AppOnboardingRepository
import com.bilatchuk.auctionhouse.data.AppSettings
import com.bilatchuk.auctionhouse.domain.onboarding.CompleteOnboardingUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.IsOnboardingCompletedUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.OnboardingRepository
import com.bilatchuk.auctionhouse.ui.auth.AuthViewModel
import com.bilatchuk.auctionhouse.ui.main.MainViewModel
import com.bilatchuk.auctionhouse.ui.onboarding.OnboardingViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { AppSettings() }
    singleOf(::AppOnboardingRepository) { bind<OnboardingRepository>() }
    factoryOf(::CompleteOnboardingUseCase)
    factoryOf(::IsOnboardingCompletedUseCase)
    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
}
