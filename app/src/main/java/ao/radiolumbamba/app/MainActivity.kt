package ao.radiolumbamba.app

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import android.content.ComponentName

class MainActivity : AppCompatActivity() {
    private var controller: MediaController? = null
    private var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 23, 48)
        window.navigationBarColor = Color.rgb(11, 23, 48)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(Color.rgb(11, 23, 48))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.logo_radio)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Logótipo Rádio BPM Angola"
        }
        root.addView(logo, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f
        ))
        val title = TextView(this).apply {
            text = "RÁDIO BPM ANGOLA"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val tagline = TextView(this).apply {
            text = "A sintonia que actualiza com verdade."
            textSize = 14f
            setTextColor(Color.rgb(255, 174, 0))
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 22)
        }
        status = TextView(this).apply {
            text = "Pronto para ouvir em direto"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }
        val play = Button(this).apply {
            text = "OUVIR AGORA"
            setOnClickListener { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
        }
        val whatsapp = Button(this).apply {
            text = "WhatsApp: +244 926 609 254"
            setOnClickListener {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://wa.me/244926609254"))
                startActivity(intent)
            }
        }
        val phone = Button(this).apply {
            text = "Ligar: 972 352 328"
            setOnClickListener {
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL,
                    android.net.Uri.parse("tel:972352328"))
                startActivity(intent)
            }
        }
        root.addView(title); root.addView(tagline); root.addView(status); root.addView(play); root.addView(whatsapp); root.addView(phone)
        setContentView(root)

        val token = SessionToken(this, ComponentName(this, RadioPlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            controller = controllerFuture?.get()
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    status.text = if (isPlaying) "A ouvir Rádio BPM Angola em direto" else "Transmissão pausada"
                    play.text = if (isPlaying) "PAUSAR" else "OUVIR AGORA"
                }
            })
        }, MoreExecutors.directExecutor())
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}

class RadioPlaybackService : MediaSessionService() {
    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build().apply {
            setMediaItem(MediaItem.fromUri("https://stream.zeno.fm/l4feq7zw5d2uv"))
            prepare()
        }
        mediaSession = MediaSession.Builder(this, player!!).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run { player.release(); release() }
        player = null
        mediaSession = null
        super.onDestroy()
    }
}
