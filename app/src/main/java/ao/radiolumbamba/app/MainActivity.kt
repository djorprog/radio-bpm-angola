
package ao.radiolumbamba.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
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
    private var controllerFuture:
        com.google.common.util.concurrent.ListenableFuture<MediaController>? = null

    private lateinit var status: TextView
    private lateinit var playButton: Button
    private lateinit var content: LinearLayout
    private lateinit var drawer: LinearLayout

    private val azul = Color.rgb(11, 23, 48)
    private val laranja = Color.rgb(255, 174, 0)
    private val branco = Color.WHITE

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = azul
        window.navigationBarColor = azul

        val frame = FrameLayout(this)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(azul)
        }

        // CABEÇALHO
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(azul)
        }

        val menuButton = Button(this).apply {
            text = "☰"
            textSize = 26f
            setTextColor(laranja)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                drawer.visibility =
                    if (drawer.visibility == View.VISIBLE) View.GONE
                    else View.VISIBLE
            }
        }

        val headerTitle = TextView(this).apply {
            text = "RÁDIO BPM ANGOLA"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(branco)
            gravity = Gravity.CENTER
        }

        header.addView(menuButton)
        header.addView(headerTitle,
            LinearLayout.LayoutParams(0, dp(50), 1f))

        main.addView(header)

        // CONTEÚDO DAS PÁGINAS
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(15), dp(20), dp(15))
        }

        val scroll = ScrollView(this)
        scroll.addView(content)

        main.addView(scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))

        // MENU INFERIOR
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(17, 36, 68))
            setPadding(dp(3), dp(8), dp(3), dp(8))
        }

        fun bottomItem(label: String, page: String) {
            val button = Button(this).apply {
                text = label
                textSize = 11f
                setTextColor(branco)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { showPage(page) }
            }
            bottom.addView(button,
                LinearLayout.LayoutParams(0, dp(55), 1f))
        }

        bottomItem("⌂\nInício", "inicio")
        bottomItem("▤\nProgramação", "programacao")
        bottomItem("☎\nWhatsApp", "whatsapp")
        bottomItem("☰\nMais", "mais")

        main.addView(bottom)

        frame.addView(main)

        // MENU LATERAL
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(25), dp(15), dp(15))
            setBackgroundColor(Color.rgb(17, 36, 68))
            visibility = View.GONE
        }

        val drawerParams = FrameLayout.LayoutParams(
            dp(280),
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.START
        )
        frame.addView(drawer, drawerParams)

        val drawerTitle = TextView(this).apply {
            text = "RÁDIO BPM ANGOLA"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(laranja)
            setPadding(0, dp(10), 0, dp(25))
        }
        drawer.addView(drawerTitle)

        fun drawerItem(label: String, page: String) {
            val button = Button(this).apply {
                text = label
                textSize = 15f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setTextColor(branco)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    drawer.visibility = View.GONE
                    showPage(page)
                }
            }
            drawer.addView(button,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(55)
                ))
        }

        drawerItem("⌂  Início", "inicio")
        drawerItem("▤  Programação", "programacao")
        drawerItem("☎  WhatsApp", "whatsapp")
        drawerItem("↗  Partilhar aplicação", "partilhar")
        drawerItem("ℹ  Sobre nós", "sobre")
        drawerItem("▣  Notícias", "noticias")

        val close = Button(this).apply {
            text = "FECHAR MENU"
            setTextColor(laranja)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { drawer.visibility = View.GONE }
        }
        drawer.addView(close)

        setContentView(frame)

        showPage("inicio")

        // LIGAÇÃO AO SERVIÇO DE RÁDIO EXISTENTE
        val token = SessionToken(
            this,
            ComponentName(this, RadioPlaybackService::class.java)
        )

        controllerFuture =
            MediaController.Builder(this, token).buildAsync()

        controllerFuture?.addListener({
            try {
                controller = controllerFuture?.get()
                controller?.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (::status.isInitialized) {
                            status.text = if (isPlaying)
                                "A ouvir Rádio BPM Angola em direto"
                            else
                                "Transmissão pausada"
                        }

                        if (::playButton.isInitialized) {
                            playButton.text =
                                if (isPlaying) "PAUSAR TRANSMISSÃO"
                                else "OUVIR AGORA"
                        }
                    }
                })
            } catch (e: Exception) {
                Toast.makeText(
                    this, "Erro ao ligar à rádio", Toast.LENGTH_LONG
                ).show()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun showPage(page: String) {
        content.removeAllViews()

        fun heading(text: String) {
            val view = TextView(this).apply {
                this.text = text
                textSize = 24f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(laranja)
                gravity = Gravity.CENTER
                setPadding(0, dp(15), 0, dp(15))
            }
            content.addView(view)
        }

        fun paragraph(text: String) {
            val view = TextView(this).apply {
                this.text = text
                textSize = 16f
                setTextColor(branco)
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(10), dp(8), dp(10))
            }
            content.addView(view)
        }

        fun actionButton(text: String, action: () -> Unit) {
            val button = Button(this).apply {
                this.text = text
                textSize = 15f
                setTextColor(azul)
                setBackgroundColor(laranja)
                setOnClickListener { action() }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(55)
            )
            params.setMargins(0, dp(8), 0, dp(8))
            content.addView(button, params)
        }

        when (page) {

            "inicio" -> {
                val logo = ImageView(this).apply {
                    setImageResource(R.drawable.logo_radio)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = "Logótipo Rádio BPM Angola"
                }
                content.addView(logo,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(190)
                    ))

                heading("RÁDIO BPM ANGOLA")
                paragraph("A sintonia que actualiza com verdade.")

                status = TextView(this).apply {
                    text = if (controller?.isPlaying == true)
                        "A ouvir Rádio BPM Angola em direto"
                    else
                        "Pronto para ouvir em direto"
                    textSize = 15f
                    setTextColor(branco)
                    gravity = Gravity.CENTER
                    setPadding(0, dp(15), 0, dp(15))
                }
                content.addView(status)

                playButton = Button(this).apply {
                    text = if (controller?.isPlaying == true)
                        "PAUSAR TRANSMISSÃO" else "OUVIR AGORA"
                    textSize = 17f
                    setTextColor(azul)
                    setBackgroundColor(laranja)
                    setOnClickListener {
                        controller?.let {
                            if (it.isPlaying) it.pause() else it.play()
                        } ?: Toast.makeText(
                            this@MainActivity,
                            "A ligar à rádio. Aguarde.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                content.addView(playButton,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
                    ))

                paragraph("Estamos consigo, onde estiver!")
            }

            "programacao" -> {
                heading("PROGRAMAÇÃO")
                paragraph("Acompanhe os programas da Rádio BPM ANGOLA.")
                paragraph("Os horários e nomes dos programas serão apresentados aqui.")
                paragraph("Em breve: programação completa.")
            }

            "whatsapp" -> {
                heading("FALE CONNOSCO")
                paragraph("Entre em contacto com a Rádio BPM ANGOLA.")
                actionButton("ABRIR WHATSAPP") {
                    startActivity(Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/244926609254")
                    ))
                }
                actionButton("LIGAR: 972 352 328") {
                    startActivity(Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:+244972352328")
                    ))
                }
            }

            "partilhar" -> {
                heading("PARTILHE A RÁDIO")
                paragraph("Ajude mais pessoas a conhecer a Rádio BPM ANGOLA.")
                actionButton("PARTILHAR APLICAÇÃO") {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Ouve a Rádio BPM ANGOLA! A sintonia que actualiza com verdade."
                        )
                    }
                    startActivity(Intent.createChooser(intent, "Partilhar rádio"))
                }
            }

            "sobre" -> {
                heading("SOBRE NÓS")
                paragraph("RÁDIO BPM ANGOLA")
                paragraph("A sintonia que actualiza com verdade.")
                paragraph("WhatsApp: +244 926 609 254")
                paragraph("Contacto: +244 972 352 328")
            }

            "noticias" -> {
                heading("NOTÍCIAS")
                paragraph("Fique ligado à Rádio BPM ANGOLA.")
                paragraph("As notícias e actualizações serão apresentadas nesta secção.")
                paragraph("Conteúdos em breve.")
            }

            "mais" -> {
                heading("MAIS OPÇÕES")
                actionButton("Programação") { showPage("programacao") }
                actionButton("WhatsApp") { showPage("whatsapp") }
                actionButton("Partilhar") { showPage("partilhar") }
                actionButton("Sobre nós") { showPage("sobre") }
                actionButton("Notícias") { showPage("noticias") }
            }
        }
    }

    override fun onDestroy() {
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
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
            setMediaItem(
                MediaItem.fromUri("https://stream.zeno.fm/l4feq7zw5d2uv")
            )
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
