
package ao.radiolumbamba.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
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
    private lateinit var playButton: Button
    private lateinit var content: LinearLayout
    private lateinit var drawer: LinearLayout

    private val blue = Color.rgb(11, 23, 48)
    private val orange = Color.rgb(255, 174, 0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = blue
        window.navigationBarColor = blue

        val frame = FrameLayout(this)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(blue)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 12, 16, 12)
        }

        val menuButton = Button(this).apply {
            text = "☰"
            textSize = 25f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { drawer.visibility = View.VISIBLE }
        }

        val headerTitle = TextView(this).apply {
            text = "RÁDIO BPM ANGOLA"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        header.addView(menuButton)
        header.addView(headerTitle, LinearLayout.LayoutParams(0, -2, 1f))
        main.addView(header)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 20, 24, 20)
        }

        main.addView(content, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8)
            setBackgroundColor(Color.rgb(18, 35, 65))
        }

        addBottomButton(bottom, "Início") { showPage("inicio") }
        addBottomButton(bottom, "Programação") { showPage("programacao") }
        addBottomButton(bottom, "Notícias") { showPage("noticias") }
        addBottomButton(bottom, "Mais") { showPage("mais") }

        main.addView(bottom)
        frame.addView(main)

        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 35, 20, 20)
            setBackgroundColor(Color.rgb(18, 35, 65))
            visibility = View.GONE
        }

        val drawerParams = FrameLayout.LayoutParams(
            280,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.START
        )

        val drawerTitle = TextView(this).apply {
            text = "RÁDIO BPM ANGOLA"
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(orange)
            setPadding(0, 10, 0, 30)
        }
        drawer.addView(drawerTitle)

        addDrawerButton("Início") { showPage("inicio"); drawer.visibility = View.GONE }
        addDrawerButton("Programação") { showPage("programacao"); drawer.visibility = View.GONE }
        addDrawerButton("WhatsApp") { openWhatsApp(); drawer.visibility = View.GONE }
        addDrawerButton("Partilhar") { shareApp(); drawer.visibility = View.GONE }
        addDrawerButton("Sobre nós") { showPage("sobre"); drawer.visibility = View.GONE }
        addDrawerButton("Notícias") { showPage("noticias"); drawer.visibility = View.GONE }

        val close = Button(this).apply {
            text = "FECHAR MENU"
            setOnClickListener { drawer.visibility = View.GONE }
        }
        drawer.addView(close)

        frame.addView(drawer, drawerParams)
        setContentView(frame)

        showPage("inicio")

        val token = SessionToken(
            this,
            ComponentName(this, RadioPlaybackService::class.java)
        )

        controllerFuture = MediaController.Builder(this, token).buildAsync()

        controllerFuture?.addListener({
            controller = controllerFuture?.get()
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    status.text = if (isPlaying) {
                        "A ouvir Rádio BPM Angola em directo"
                    } else {
                        "Transmissão pausada"
                    }

                    playButton.text = if (isPlaying) "PAUSAR" else "OUVIR AGORA"
                }
            })
        }, MoreExecutors.directExecutor())
    }

    private fun addBottomButton(
        layout: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 11f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { action() }
        }

        layout.addView(button, LinearLayout.LayoutParams(0, 55, 1f))
    }

    private fun addDrawerButton(label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 16f
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { action() }
        }
        drawer.addView(button)
    }

    private fun showPage(page: String) {
        content.removeAllViews()

        when (page) {
            "inicio" -> {
                val logo = ImageView(this).apply {
                    setImageResource(R.drawable.logo_radio)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }

                content.addView(logo, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                ))

                addText("RÁDIO BPM ANGOLA", 25f, Color.WHITE, true)
                addText("A sintonia que actualiza com verdade.", 15f, orange)

                status = TextView(this).apply {
                    text = "Pronto para ouvir em directo"
                    textSize = 16f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    setPadding(0, 25, 0, 15)
                }
                content.addView(status)

                playButton = Button(this).apply {
                    text = if (controller?.isPlaying == true) "PAUSAR" else "OUVIR AGORA"
                    setOnClickListener {
                        controller?.let {
                            if (it.isPlaying) it.pause() else it.play()
                        }
                    }
                }
                content.addView(playButton)

                val whatsapp = Button(this).apply {
                    text = "WHATSAPP: +244 926 609 254"
                    setOnClickListener { openWhatsApp() }
                }
                content.addView(whatsapp)

                val phone = Button(this).apply {
                    text = "LIGAR: +244 972 352 328"
                    setOnClickListener {
                        startActivity(Intent(Intent.ACTION_DIAL,
                            Uri.parse("tel:972352328")))
                    }
                }
                content.addView(phone)
            }

            "programacao" -> {
                addText("PROGRAMAÇÃO", 25f, orange, true)
                addText("Acompanhe os programas da Rádio BPM ANGOLA.", 17f, Color.WHITE)
                addText("Em breve: horários e programas da nossa rádio.", 15f, Color.WHITE)
            }

            "noticias" -> {
                addText("NOTÍCIAS", 25f, orange, true)
                addText("Fique ligado às novidades.", 17f, Color.WHITE)
                addText("Em breve, as últimas notícias estarão disponíveis aqui.", 15f, Color.WHITE)
            }

            "sobre" -> {
                addText("SOBRE NÓS", 25f, orange, true)
                addText("RÁDIO BPM ANGOLA", 21f, Color.WHITE, true)
                addText("A sintonia que actualiza com verdade.", 16f, Color.WHITE)
                addText("WhatsApp: +244 926 609 254", 15f, Color.WHITE)
                addText("Telefone: +244 972 352 328", 15f, Color.WHITE)
            }

            "mais" -> {
                addText("MAIS OPÇÕES", 25f, orange, true)
                addPageButton("WhatsApp") { openWhatsApp() }
                addPageButton("Partilhar aplicação") { shareApp() }
                addPageButton("Sobre nós") { showPage("sobre") }
            }
        }
    }

    private fun addText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {
        val text = TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(5, 10, 5, 10)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
        content.addView(text)
    }

    private fun addPageButton(label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        content.addView(button)
    }

    private fun openWhatsApp() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/244926609254")
        )
        startActivity(intent)
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Ouve a Rádio BPM ANGOLA: https://djorprog.github.io/radio-bpm-angola/"
            )
        }
        startActivity(Intent.createChooser(intent, "Partilhar Rádio BPM ANGOLA"))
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

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.release()
        player?.release()
        mediaSession = null
        player = null
        super.onDestroy()
    }
}
