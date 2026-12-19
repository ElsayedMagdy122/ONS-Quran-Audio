package dev.sayed.uns.presentation.di

import dev.sayed.uns.presentation.screens.player.PlayerViewModel
import dev.sayed.uns.presentation.screens.lyrics.LyricsViewModel
import dev.sayed.uns.presentation.screens.home.HomeViewModel
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepository
import dev.sayed.uns.presentation.screens.lyrics.repository.QuranRepositoryImpl
import dev.sayed.uns.presentation.repository.BatteryOptimizationRepositoryImpl
import dev.sayed.uns.repository.BatteryOptimizationRepository
import dev.sayed.uns.presentation.screens.search.SearchViewModel
import dev.sayed.uns.presentation.screens.reciter_detail.ReciterDetailViewModel
import dev.sayed.uns.presentation.screens.album_detail.AlbumDetailViewModel
import dev.sayed.uns.presentation.screens.playlist_detail.PlaylistDetailViewModel
import dev.sayed.uns.presentation.screens.more.MoreViewModel
import dev.sayed.uns.presentation.screens.library.LibraryViewModel
import dev.sayed.uns.presentation.screens.library.detail.LibraryListDetailViewModel
import dev.sayed.uns.presentation.screens.section_detail.SectionDetailViewModel
import dev.sayed.uns.presentation.components.TrackOptionsViewModel
import dev.sayed.uns.presentation.screens.login.LoginViewModel
import dev.sayed.uns.presentation.screens.signup.SignUpViewModel
import dev.sayed.uns.presentation.screens.notifications.NotificationsViewModel
import dev.sayed.uns.presentation.donation.DonationViewModel
import dev.sayed.uns.presentation.screens.random_reciter.RandomReciterViewModel
import dev.sayed.uns.presentation.screens.reminders.ReminderSettingsViewModel
import dev.sayed.uns.presentation.screens.insights.InsightsViewModel
import dev.sayed.uns.presentation.screens.leaderboard.LeaderboardViewModel
import dev.sayed.uns.presentation.screens.subscription.SubscriptionViewModel
import dev.sayed.uns.presentation.screens.edit_profile.EditProfileViewModel
import dev.sayed.uns.presentation.screens.forgot_password.ForgotPasswordViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    singleOf(::QuranRepositoryImpl) { bind<QuranRepository>() }
    singleOf(::BatteryOptimizationRepositoryImpl) { bind<BatteryOptimizationRepository>() }
    viewModelOf(::PlayerViewModel)
    viewModelOf(::LyricsViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::ReciterDetailViewModel)
    viewModelOf(::AlbumDetailViewModel)
    viewModelOf(::PlaylistDetailViewModel)
    viewModelOf(::MoreViewModel)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::LibraryListDetailViewModel)
    viewModelOf(::SectionDetailViewModel)
    viewModelOf(::TrackOptionsViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignUpViewModel)
    viewModelOf(::DonationViewModel)
    viewModelOf(::NotificationsViewModel)
    viewModelOf(::RandomReciterViewModel)
    viewModelOf(::ReminderSettingsViewModel)
    viewModelOf(::InsightsViewModel)
    viewModelOf(::LeaderboardViewModel)
    viewModelOf(::SubscriptionViewModel)
    viewModelOf(::EditProfileViewModel)
    viewModelOf(::ForgotPasswordViewModel)
}
