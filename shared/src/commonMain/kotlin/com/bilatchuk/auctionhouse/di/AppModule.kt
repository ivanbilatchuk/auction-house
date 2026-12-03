package com.bilatchuk.auctionhouse.di

import com.bilatchuk.auctionhouse.data.AppOnboardingRepository
import com.bilatchuk.auctionhouse.data.AppSettings
import com.bilatchuk.auctionhouse.data.collection.RoomCollectionRepository
import com.bilatchuk.auctionhouse.data.local.AuctionDatabase
import com.bilatchuk.auctionhouse.data.local.getRoomDatabase
import com.bilatchuk.auctionhouse.domain.auth.GetCurrentUserUseCase
import com.bilatchuk.auctionhouse.domain.auth.IsLoggedInUseCase
import com.bilatchuk.auctionhouse.domain.auth.LoginUseCase
import com.bilatchuk.auctionhouse.domain.auth.LogoutUseCase
import com.bilatchuk.auctionhouse.domain.auth.ObserveSessionExpiredUseCase
import com.bilatchuk.auctionhouse.domain.auth.RegisterUseCase
import com.bilatchuk.auctionhouse.domain.auth.RequestPasswordResetUseCase
import com.bilatchuk.auctionhouse.domain.auth.ResendVerificationUseCase
import com.bilatchuk.auctionhouse.domain.catalog.GetLotDetailsUseCase
import com.bilatchuk.auctionhouse.domain.catalog.GetLotsPageUseCase
import com.bilatchuk.auctionhouse.domain.collection.CollectionRepository
import com.bilatchuk.auctionhouse.domain.collection.ObserveSavedLotIdsUseCase
import com.bilatchuk.auctionhouse.domain.collection.ObserveSavedLotsUseCase
import com.bilatchuk.auctionhouse.domain.collection.RemoveSavedLotUseCase
import com.bilatchuk.auctionhouse.domain.collection.ToggleSavedLotUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.CompleteOnboardingUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.IsOnboardingCompletedUseCase
import com.bilatchuk.auctionhouse.domain.onboarding.OnboardingRepository
import com.bilatchuk.auctionhouse.ui.auth.AuthViewModel
import com.bilatchuk.auctionhouse.ui.catalog.CatalogViewModel
import com.bilatchuk.auctionhouse.ui.collection.CollectionViewModel
import com.bilatchuk.auctionhouse.ui.main.AccountViewModel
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
    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)
    factoryOf(::RequestPasswordResetUseCase)
    factoryOf(::ResendVerificationUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsLoggedInUseCase)
    factoryOf(::ObserveSessionExpiredUseCase)
    factoryOf(::GetLotsPageUseCase)
    factoryOf(::GetLotDetailsUseCase)
    single<AuctionDatabase> { getRoomDatabase(get()) }
    single<CollectionRepository> { RoomCollectionRepository(get()) }
    factoryOf(::ObserveSavedLotIdsUseCase)
    factoryOf(::ObserveSavedLotsUseCase)
    factoryOf(::RemoveSavedLotUseCase)
    factoryOf(::ToggleSavedLotUseCase)
    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::AccountViewModel)
    viewModelOf(::CatalogViewModel)
    viewModelOf(::CollectionViewModel)
}
