package br.edu.ifsc.eventos

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.content.Intent
import com.google.zxing.integration.android.IntentIntegrator
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

/** Student-facing IFSC Eventos screen. Built with Android Views to keep the existing project setup. */
class MainActivity : Activity() {
    private val io = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private lateinit var scrollView: ScrollView
    private var secondaryBack: View? = null
    private var secondaryContent: View? = null
    private lateinit var status: TextView
    private lateinit var catalog: LinearLayout
    private lateinit var refreshButton: TextView
    private var studentId: Long = 1L // Demo student seeded by the API
    private var contents = JSONArray()
    private var loading = false

    private val green = Color.rgb(22, 125, 77)
    private val greenDark = Color.rgb(15, 87, 54)
    private val greenSoft = Color.rgb(226, 245, 234)
    private val canvas = Color.rgb(246, 249, 247)
    private val ink = Color.rgb(27, 43, 35)
    private val muted = Color.rgb(102, 119, 109)
    private val line = Color.rgb(226, 235, 229)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = greenDark
        window.navigationBarColor = canvas
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
            setBackgroundColor(canvas)
        }
        scrollView = ScrollView(this).apply {
            clipToPadding = false
            setFillViewport(true)
            addView(root)
        }
        setContentView(scrollView)
        buildHeader()
        buildQuickActions()
        buildCatalogSection()
        loadCatalog()
    }

    private fun buildHeader() {
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = TextView(this).apply {
            text = "IF"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(green, 15)
        }
        brandRow.addView(logo, LinearLayout.LayoutParams(dp(46), dp(46)))
        val brandText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
            addView(label("IFSC EVENTOS", 13f, greenDark, true))
            addView(label("Portal do estudante", 12f, muted, false).apply { setPadding(0, dp(2), 0, 0) })
        }
        brandRow.addView(brandText, LinearLayout.LayoutParams(0, -2, 1f))
        refreshButton = label("↻", 26f, greenDark, true).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.WHITE, 14, line)
            setOnClickListener { loadCatalog(force = true) }
            contentDescription = "Atualizar atividades"
        }
        brandRow.addView(refreshButton, LinearLayout.LayoutParams(dp(46), dp(46)))
        root.addView(brandRow)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(greenDark, green)).apply {
                cornerRadius = dp(24).toFloat()
            }
        }
        val eyebrow = label("SUA JORNADA NO IFSC", 11f, Color.rgb(205, 241, 218), true)
        eyebrow.letterSpacing = .08f
        hero.addView(eyebrow)
        hero.addView(label("Olá, estudante! 👋", 27f, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(6))
        })
        hero.addView(label("Descubra eventos, participe de atividades e acompanhe suas conquistas acadêmicas.", 14f, Color.rgb(235, 249, 239), false))
        status = label("Conectando à plataforma…", 12f, Color.rgb(220, 245, 228), true).apply {
            setPadding(0, dp(17), 0, 0)
        }
        hero.addView(status)
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(22)
        root.addView(hero, params)
    }

    private fun buildQuickActions() {
        root.addView(sectionTitle("Acesso rápido", "O que você deseja fazer hoje?"))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(quickAction("✓", "Minhas tarefas", "Organize seu dia") { loadTasks() }, LinearLayout.LayoutParams(0, -1, 1f).apply { marginEnd = dp(7) })
        row.addView(quickAction("★", "Meu ranking", "Veja seu progresso") { loadRanking() }, LinearLayout.LayoutParams(0, -1, 1f).apply { marginStart = dp(7) })
        root.addView(row)
        root.addView(quickAction("▦", "Ler QR Code / Check-in", "Acesso para organizadores") { startQrCheckIn() }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    private fun startQrCheckIn() {
        val tokenInput = EditText(this).apply { hint = "Token JWT de ADMIN/ORGANIZER"; inputType =  android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        AlertDialog.Builder(this).setTitle("Autenticação do organizador")
            .setMessage("Informe o token JWT de uma conta ADMIN ou ORGANIZER para registrar presença.")
            .setView(tokenInput).setNegativeButton("Cancelar", null).setPositiveButton("Continuar") { _, _ ->
                val jwt = tokenInput.text.toString().trim()
                if (jwt.isBlank()) { Toast.makeText(this, "Token JWT obrigatório", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                ApiClient.authToken = jwt
                IntentIntegrator(this).setDesiredBarcodeFormats(IntentIntegrator.QR_CODE).setPrompt("Aponte para o QR Code de check-in").setBeepEnabled(false).setOrientationLocked(false).initiateScan()
            }.show()
    }

    @Deprecated("ZXing embedded returns scan results through onActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            if (result.contents == null) Toast.makeText(this, "Leitura cancelada", Toast.LENGTH_SHORT).show()
            else {
                val raw = result.contents.trim()
                val token = raw.substringAfterLast("/check-in/").substringAfterLast("token=").trim()
                io.execute {
                    try {
                        val response = ApiClient.post("/check-in/$token", JSONObject())
                        runOnUiThread { AlertDialog.Builder(this).setTitle("Check-in confirmado").setMessage("Presença registrada com sucesso.").setPositiveButton("OK", null).show() }
                    } catch (e: Exception) {
                        runOnUiThread { AlertDialog.Builder(this).setTitle("Não foi possível registrar").setMessage(e.message ?: "Falha no check-in. Confira o token e a conexão.").setPositiveButton("OK", null).show() }
                    }
                }
            }
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun buildCatalogSection() {
        root.addView(sectionTitle("Explore atividades", "Encontre sua próxima experiência"))
        catalog = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(catalog)
    }

    private fun sectionTitle(title: String, subtitle: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(25), 0, dp(13))
        }
        box.addView(label(title, 20f, ink, true))
        box.addView(label(subtitle, 12f, muted, false).apply { setPadding(0, dp(4), 0, 0) })
        return box
    }

    private fun quickAction(icon: String, title: String, subtitle: String, action: () -> Unit): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(16), dp(12), dp(16))
            background = rounded(Color.WHITE, 18, line)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        val iconView = label(icon, 20f, green, true).apply {
            gravity = Gravity.CENTER
            background = rounded(greenSoft, 12)
        }
        card.addView(iconView, LinearLayout.LayoutParams(dp(42), dp(42)))
        card.addView(label(title, 14f, ink, true).apply { setPadding(0, dp(13), 0, dp(4)) })
        card.addView(label(subtitle, 11f, muted, false))
        return card
    }

    private fun loadCatalog(force: Boolean = false) {
        if (loading) return
        loading = true
        status.text = "Buscando atividades disponíveis…"
        refreshButton.alpha = .55f
        io.execute {
            try {
                val response = ApiClient.get("/public/content")
                runOnUiThread {
                    contents = response
                    catalog.removeAllViews()
                    status.text = "${contents.length()} atividades disponíveis"
                    status.setTextColor(Color.rgb(220, 245, 228))
                    if (contents.length() == 0) {
                        catalog.addView(emptyState("Nenhuma atividade por enquanto", "Volte mais tarde para conferir as novidades."))
                    } else {
                        for (i in 0 until contents.length()) catalog.addView(contentCard(contents.getJSONObject(i)))
                    }
                    loading = false
                    refreshButton.alpha = 1f
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Não foi possível conectar à API"
                    status.setTextColor(Color.rgb(255, 220, 210))
                    catalog.removeAllViews()
                    catalog.addView(emptyState("Não conseguimos carregar as atividades", "Confira se o Docker está ativo e se o celular está na mesma rede Wi-Fi do computador."))
                    val retry = primaryAction("Tentar novamente") { loadCatalog(force = true) }
                    val p = LinearLayout.LayoutParams(-1, dp(48)); p.topMargin = dp(10)
                    catalog.addView(retry, p)
                    loading = false
                    refreshButton.alpha = 1f
                }
            }
        }
    }

    private fun contentCard(item: JSONObject): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(17), dp(17), dp(16))
            background = rounded(Color.WHITE, 20, line)
        }
        val type = item.optString("type", "EVENT")
        val badge = label(typeLabel(type), 10f, greenDark, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(greenSoft, 30)
        }
        card.addView(badge, LinearLayout.LayoutParams(-2, -2))
        card.addView(label(item.optString("title", "Atividade do IFSC"), 18f, ink, true).apply {
            setPadding(0, dp(11), 0, dp(6))
        })
        val description = item.optString("description", "").trim()
        if (description.isNotEmpty() && description != "null") {
            card.addView(label(description, 13f, muted, false))
        }
        val metaParts = mutableListOf<String>()
        item.optString("location").takeIf { it.isNotBlank() && it != "null" }?.let { metaParts.add("⌖  $it") }
        item.optString("workloadHours").takeIf { it.isNotBlank() && it != "0" && it != "null" }?.let { metaParts.add("◷  $it h") }
        if (metaParts.isNotEmpty()) {
            card.addView(label(metaParts.joinToString("     "), 11f, muted, false).apply { setPadding(0, dp(13), 0, dp(13)) })
        } else {
            card.addView(View(this), LinearLayout.LayoutParams(1, dp(12)))
        }
        if (type != "NEWS") {
            card.addView(primaryAction("Inscrever-se  →") { enroll(item.optLong("id")) }, LinearLayout.LayoutParams(-1, dp(46)))
        } else {
            card.addView(label("Confira as informações desta notícia no portal.", 12f, greenDark, true))
        }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(12)
        card.layoutParams = params
        return card
    }

    private fun emptyState(title: String, message: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(25), dp(20), dp(25))
            background = rounded(Color.WHITE, 18, line)
        }
        box.addView(label("◌", 30f, green, true).apply { gravity = Gravity.CENTER })
        box.addView(label(title, 16f, ink, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(5)) })
        box.addView(label(message, 12f, muted, false).apply { gravity = Gravity.CENTER; textAlignment = View.TEXT_ALIGNMENT_CENTER })
        return box
    }

    private fun primaryAction(text: String, action: () -> Unit): View = TextView(this).apply {
        this.text = text
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        background = rounded(green, 13)
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        includeFontPadding = true
    }

    private fun rounded(color: Int, radiusDp: Int, strokeColor: Int? = null): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeColor != null) setStroke(dp(1), strokeColor)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun typeLabel(type: String) = when (type) {
        "COURSE" -> "CURSO"
        "EVENT" -> "EVENTO"
        "LECTURE" -> "PALESTRA"
        else -> "NOTÍCIA"
    }

    private fun enroll(contentId: Long) {
        io.execute {
            try {
                ApiClient.post("/enrollments", JSONObject().put("studentId", studentId).put("contentId", contentId))
                runOnUiThread { Toast.makeText(this, "Inscrição realizada!", Toast.LENGTH_SHORT).show() }
            } catch (e: Exception) {
                runOnUiThread { Toast.makeText(this, e.message ?: "Não foi possível realizar a inscrição", Toast.LENGTH_LONG).show() }
            }
        }
    }

    private fun loadTasks() {
        io.execute {
            try {
                val tasks = ApiClient.get("/students/$studentId/tasks")
                runOnUiThread {
                    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                    box.addView(sectionTitle("Minhas tarefas", "Organize suas atividades"))
                    if (tasks.length() == 0) box.addView(emptyState("Tudo em dia!", "Você ainda não tem tarefas cadastradas."))
                    for (i in 0 until tasks.length()) {
                        val task = tasks.getJSONObject(i)
                        val row = TextView(this).apply {
                            text = (if (task.optBoolean("completed")) "✓  " else "○  ") + task.optString("title")
                            textSize = 14f
                            setTextColor(ink)
                            setPadding(dp(14), dp(14), dp(14), dp(14))
                            background = rounded(Color.WHITE, 12, line)
                        }
                        val p = LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(8); box.addView(row, p)
                    }
                    val input = EditText(this).apply {
                        hint = "Digite uma nova tarefa"
                        textSize = 14f
                        isSingleLine = true
                        setPadding(dp(12), 0, dp(12), 0)
                        background = rounded(Color.WHITE, 12, line)
                    }
                    box.addView(input, LinearLayout.LayoutParams(-1, dp(52)))
                    val add = primaryAction("Adicionar tarefa") {
                        val title = input.text.toString().trim()
                        if (title.isEmpty()) { input.error = "Informe o nome da tarefa" }
                        else io.execute {
                            try {
                                ApiClient.post("/tasks", JSONObject().put("studentId", studentId).put("title", title))
                                runOnUiThread { Toast.makeText(this, "Tarefa criada", Toast.LENGTH_SHORT).show(); loadTasks() }
                            } catch (e: Exception) { runOnUiThread { Toast.makeText(this, e.message ?: "Erro ao criar tarefa", Toast.LENGTH_LONG).show() } }
                        }
                    }
                    val p = LinearLayout.LayoutParams(-1, dp(48)); p.topMargin = dp(10); box.addView(add, p)
                    showOverlayContent(box)
                }
            } catch (e: Exception) { runOnUiThread { Toast.makeText(this, e.message ?: "Não foi possível carregar tarefas", Toast.LENGTH_LONG).show() } }
        }
    }

    private fun loadRanking() {
        io.execute {
            try {
                val data = ApiClient.get("/students/ranking")
                runOnUiThread {
                    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                    box.addView(sectionTitle("Meu ranking", "Cursos concluídos pela comunidade"))
                    val sorted = (0 until data.length()).map { data.getJSONObject(it) }.sortedByDescending { it.optInt("completedCourses") }
                    if (sorted.isEmpty()) box.addView(emptyState("Ranking indisponível", "Ainda não há dados para exibir."))
                    sorted.forEachIndexed { index, student ->
                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(dp(14), dp(13), dp(14), dp(13))
                            background = rounded(Color.WHITE, 14, line)
                        }
                        val rankColor = if (index == 0) greenDark else muted
                        row.addView(label("${index + 1}", 17f, rankColor, true).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(32), -2))
                        row.addView(label(student.optString("name"), 14f, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
                        row.addView(label("${student.optInt("completedCourses")} cursos", 12f, greenDark, true))
                        val p = LinearLayout.LayoutParams(-1, -2); p.bottomMargin = dp(8); box.addView(row, p)
                    }
                    showOverlayContent(box)
                }
            } catch (e: Exception) { runOnUiThread { Toast.makeText(this, e.message ?: "Não foi possível carregar o ranking", Toast.LENGTH_LONG).show() } }
        }
    }

    /** Show secondary screens below the main content, without creating a second Activity. */
    private fun showOverlayContent(content: View) {
        secondaryBack?.let { root.removeView(it) }
        secondaryContent?.let { root.removeView(it) }
        val back = TextView(this).apply {
            text = "←  Voltar às atividades"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(greenDark)
            setPadding(0, dp(18), 0, dp(8))
            setOnClickListener {
                secondaryBack?.let { view -> root.removeView(view) }
                secondaryContent?.let { view -> root.removeView(view) }
                secondaryBack = null
                secondaryContent = null
            }
        }
        secondaryBack = back
        secondaryContent = content
        root.addView(back)
        root.addView(content)
        scrollView.post { scrollView.smoothScrollTo(0, back.top) }
    }

    override fun onDestroy() {
        super.onDestroy()
        io.shutdown()
    }
}
