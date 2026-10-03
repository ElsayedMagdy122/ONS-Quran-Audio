package dev.sayed.uns.data.player

import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import org.koin.android.ext.android.inject

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private val exoPlayer: ExoPlayer by inject()
    private var session: MediaSession? = null

    companion object {
        var onNext: (() -> Unit)? = null
        var onPrevious: (() -> Unit)? = null
        var onFavoriteToggle: (() -> Unit)? = null
    }

    override fun onCreate() {
        super.onCreate()

        val forwarding = object : ForwardingPlayer(exoPlayer) {
            override fun getAvailableCommands(): Player.Commands =
                super.getAvailableCommands().buildUpon()
                    .add(Player.COMMAND_SEEK_TO_NEXT)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .build()

            override fun isCommandAvailable(command: Int): Boolean =
                command == Player.COMMAND_SEEK_TO_NEXT ||
                command == Player.COMMAND_SEEK_TO_PREVIOUS ||
                super.isCommandAvailable(command)

            override fun seekToNext() { onNext?.invoke() }
            override fun seekToPrevious() { onPrevious?.invoke() }
            override fun seekToNextMediaItem() { onNext?.invoke() }
            override fun seekToPreviousMediaItem() { onPrevious?.invoke() }
        }

        val customButtons = listOf(
            CommandButton.Builder()
                .setDisplayName("Favorite")
                .setIconResId(android.R.drawable.star_on)
                .setSessionCommand(SessionCommand("ACTION_FAVORITE", Bundle.EMPTY))
                .build()
        )

        session = MediaSession.Builder(this, forwarding)
            .setCustomLayout(customButtons)
            .setCallback(object : MediaSession.Callback {
                override fun onCustomCommand(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    customCommand: SessionCommand,
                    args: Bundle
                ): ListenableFuture<SessionResult> {
                    if (customCommand.customAction == "ACTION_FAVORITE") {
                        onFavoriteToggle?.invoke()
                    }
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
            })
            .build()

        setMediaNotificationProvider(
            DefaultMediaNotificationProvider(this)
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = session?.player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        session?.release()
        session = null
        super.onDestroy()
    }
}
