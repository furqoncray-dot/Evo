package com.example.poloslauncher; import android.accessibilityservice.AccessibilityService; import android.app.Activity; import android.content.ComponentName; import android.content.Context; import android.content.Intent; import android.graphics.Canvas; import android.graphics.Color; import android.graphics.Paint; import android.graphics.RectF; import android.graphics.Typeface; import android.graphics.drawable.GradientDrawable; import android.media.MediaMetadata; import android.media.session.MediaController; import android.media.session.MediaSessionManager; import android.os.Bundle; import android.os.Handler; import android.os.Looper; import android.os.SystemClock; import android.provider.Settings; import android.service.notification.NotificationListenerService; import android.text.TextUtils; import android.view.Gravity; import android.view.View; import android.view.WindowInsets; import android.view.accessibility.AccessibilityEvent; import android.view.animation.DecelerateInterpolator; import android.widget.FrameLayout; import android.widget.ImageView; import android.widget.LinearLayout; import android.widget.TextView; import java.text.SimpleDateFormat; import java.util.Calendar; import java.util.Date; import java.util.Locale; import kotlin.math.cos; import kotlin.math.sin; class Pendengar : NotificationListenerService() { }; class Akses : AccessibilityService() { companion object { var contoh: Akses? = null; }; override fun onServiceConnected() { contoh = this; }; override fun onAccessibilityEvent(event: AccessibilityEvent?) { }; override fun onInterrupt() { }; fun kunci() { performGlobalAction(8); }; }; class Orbit(context: Context) : View(context) { var fraksi: Float = 0f; private val cat: Paint = Paint(1); override fun onDraw(canvas: Canvas) { super.onDraw(canvas); val tengahX = width.div(2f); val tengahY = height.div(2f); val jariX = width.div(2f).minus(14f); val jariY = height.div(2f).minus(14f); cat.style = Paint.Style.STROKE; cat.strokeWidth = 1.5f; cat.color = Color.WHITE; cat.alpha = 50; canvas.drawOval(RectF(tengahX.minus(jariX), tengahY.minus(jariY), tengahX.plus(jariX), tengahY.plus(jariY)), cat); cat.style = Paint.Style.FILL; val kepala = fraksi.times(360).minus(90).toDouble().times(Math.PI).div(180); for (i in 40 downTo 1) { val sudut = kepala.minus(i.times(0.035)); val x = tengahX.plus(cos(sudut).times(jariX).toFloat()); val y = tengahY.plus(sin(sudut).times(jariY).toFloat()); cat.alpha = 200.minus(i.times(5)); canvas.drawCircle(x, y, 4f.minus(i.times(0.07f)), cat); }; val hx = tengahX.plus(cos(kepala).times(jariX).toFloat()); val hy = tengahY.plus(sin(kepala).times(jariY).toFloat()); cat.alpha = 60; canvas.drawCircle(hx, hy, 16f, cat); cat.alpha = 140; canvas.drawCircle(hx, hy, 9f, cat); cat.alpha = 255; canvas.drawCircle(hx, hy, 5f, cat); }; }; class Garis(context: Context) : View(context) { var fraksi: Float = 0f; private val cat: Paint = Paint(1); override fun onDraw(canvas: Canvas) { super.onDraw(canvas); val y = height.div(2f); cat.color = Color.DKGRAY; cat.strokeWidth = 4f; canvas.drawLine(0f, y, width.toFloat(), y, cat); cat.color = Color.WHITE; canvas.drawLine(0f, y, width.times(fraksi), y, cat); cat.style = Paint.Style.FILL; canvas.drawCircle(width.times(fraksi), y, 7f, cat); }; }; class MainActivity : Activity() { private lateinit var jam: TextView; private lateinit var hari: TextView; private lateinit var tanggal: TextView; private lateinit var orbit: Orbit; private lateinit var sampul: ImageView; private lateinit var judul: TextView; private lateinit var penyanyi: TextView; private lateinit var tombol: TextView; private lateinit var garis: Garis; private lateinit var waktuKiri: TextView; private lateinit var waktuKanan: TextView; private var kontrol: MediaController? = null; private var menitLama: String = ""; private var hitung: Int = 0; private var ketukTerakhir: Long = 0; private val g: String = Char(95).toString(); private val handler = Handler(Looper.getMainLooper()); private val update = object : Runnable { override fun run() { val teksBaru = SimpleDateFormat("HH\nmm", Locale.getDefault()).format(Date()); if (menitLama.isNotEmpty() && teksBaru != menitLama) { jam.animate().alpha(0f).translationY(-dp(16).toFloat()).setDuration(200).withEndAction { jam.text = teksBaru; jam.translationY = dp(16).toFloat(); jam.animate().alpha(1f).translationY(0f).setDuration(300).setInterpolator(DecelerateInterpolator()).start(); }.start(); } else { jam.text = teksBaru; }; menitLama = teksBaru; hari.text = "• " + SimpleDateFormat("EEEE", Locale("id", "ID")).format(Date()).uppercase(); tanggal.text = SimpleDateFormat("d\nMMMM\nyyyy", Locale("id", "ID")).format(Date()); val kalender = Calendar.getInstance(); orbit.fraksi = (kalender.get(Calendar.SECOND) + kalender.get(Calendar.MILLISECOND) / 1000f) / 60f; orbit.invalidate(); hitung = hitung + 1; if (hitung % 10 == 0) segarkanMusik(); handler.postDelayed(this, 100); } }; private fun dp(n: Int): Int { return n.times(resources.displayMetrics.density).toInt(); }; private fun bingkai(): GradientDrawable { val b = GradientDrawable(); b.cornerRadius = dp(24).toFloat(); b.setColor(Color.parseColor("#0A0A0A")); b.setStroke(dp(1), Color.parseColor("#444444")); return b; }; private fun formatWaktu(ms: Long): String { val detik = ms.div(1000); return detik.div(60).toString() + ":" + detik.rem(60).toString().padStart(2, '0'); }; private fun adaIzin(): Boolean { val daftar = Settings.Secure.getString(contentResolver, "enabled" + g + "notification" + g + "listeners") ?: ""; return daftar.contains(packageName); }; private fun ketuk() { val sekarang = SystemClock.elapsedRealtime(); if (sekarang.minus(ketukTerakhir) < 350) { if (Akses.contoh != null) { Akses.contoh?.kunci(); } else { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }; ketukTerakhir = 0; } else { ketukTerakhir = sekarang; }; }; private fun segarkanMusik() { if (!adaIzin()) { judul.text = "Pencet buat izinin baca musik"; penyanyi.text = ""; tombol.text = ""; kontrol = null; return; }; try { val manajer = getSystemService("media" + g + "session") as MediaSessionManager; val sesi = manajer.getActiveSessions(ComponentName(this, Pendengar::class.java)); kontrol = null; for (s in sesi) { if (kontrol == null) kontrol = s; if (s.playbackState?.state == 3) kontrol = s; }; val meta = kontrol?.metadata; val nama = meta?.getString(MediaMetadata.METADATA_KEY_TITLE); if (kontrol == null || nama.isNullOrEmpty()) { judul.text = "Gak ada lagu muter"; penyanyi.text = ""; tombol.text = ""; garis.fraksi = 0f; garis.invalidate(); waktuKiri.text = ""; waktuKanan.text = ""; } else { judul.text = nama; penyanyi.text = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""; val gambar = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART); if (gambar != null) sampul.setImageBitmap(gambar); tombol.text = if (kontrol?.playbackState?.state == 3) "🔲" else "▶"; val durasi = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0; val posisi = kontrol?.playbackState?.position ?: 0; garis.fraksi = if (durasi > 0) posisi.toFloat().div(durasi) else 0f; garis.invalidate(); waktuKiri.text = formatWaktu(posisi); waktuKanan.text = "-" + formatWaktu(durasi.minus(posisi).coerceAtLeast(0)); }; } catch (e: Exception) { judul.text = "Pencet buat izinin baca musik"; penyanyi.text = ""; tombol.text = ""; }; }; override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); val root = FrameLayout(this); root.setBackgroundColor(Color.BLACK); root.setOnClickListener { ketuk(); }; val kartu = LinearLayout(this); kartu.orientation = LinearLayout.VERTICAL; kartu.background = bingkai(); kartu.setPadding(dp(24), dp(20), dp(24), dp(12)); kartu.alpha = 0f; kartu.translationY = dp(40).toFloat(); kartu.setOnClickListener { ketuk(); }; val baris = LinearLayout(this); baris.orientation = LinearLayout.HORIZONTAL; jam = TextView(this); jam.setTextColor(Color.WHITE); jam.textSize = 76f; jam.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL); jam.setLineSpacing(0f, 0.95f); baris.addView(jam, LinearLayout.LayoutParams(dp(140), LinearLayout.LayoutParams.WRAP_CONTENT)); tanggal = TextView(this); tanggal.setTextColor(Color.WHITE); tanggal.textSize = 22f; tanggal.gravity = Gravity.END; tanggal.setLineSpacing(0f, 1.1f); baris.addView(tanggal, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)); kartu.addView(baris); hari = TextView(this); hari.setTextColor(Color.LTGRAY); hari.textSize = 14f; hari.letterSpacing = 0.3f; val ukuranHari = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT); ukuranHari.topMargin = dp(8); ukuranHari.leftMargin = dp(4); kartu.addView(hari, ukuranHari); orbit = Orbit(this); kartu.addView(orbit, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(110))); root.addView(kartu, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.TOP; leftMargin = dp(16); rightMargin = dp(16); topMargin = dp(40); }); val bar = LinearLayout(this); bar.orientation = LinearLayout.VERTICAL; bar.setPadding(dp(16), dp(14), dp(16), dp(10)); bar.background = bingkai(); bar.alpha = 0f; bar.translationY = dp(80).toFloat(); val barisMusik = LinearLayout(this); barisMusik.orientation = LinearLayout.HORIZONTAL; barisMusik.gravity = Gravity.CENTER_VERTICAL; sampul = ImageView(this); sampul.setBackgroundColor(Color.DKGRAY); sampul.scaleType = ImageView.ScaleType.CENTER_CROP; barisMusik.addView(sampul, LinearLayout.LayoutParams(dp(52), dp(52))); val teksMusik = LinearLayout(this); teksMusik.orientation = LinearLayout.VERTICAL; teksMusik.setPadding(dp(12), 0, dp(8), 0); judul = TextView(this); judul.setTextColor(Color.WHITE); judul.textSize = 15f; judul.maxLines = 1; judul.ellipsize = TextUtils.TruncateAt.END; teksMusik.addView(judul); penyanyi = TextView(this); penyanyi.setTextColor(Color.GRAY); penyanyi.textSize = 13f; penyanyi.maxLines = 1; penyanyi.ellipsize = TextUtils.TruncateAt.END; teksMusik.addView(penyanyi); barisMusik.addView(teksMusik, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)); val sebelum = TextView(this); sebelum.text = "⏮"; sebelum.setTextColor(Color.WHITE); sebelum.textSize = 20f; sebelum.gravity = Gravity.CENTER; sebelum.setOnClickListener { kontrol?.transportControls?.skipToPrevious(); }; barisMusik.addView(sebelum, LinearLayout.LayoutParams(dp(40), dp(48))); tombol = TextView(this); tombol.setTextColor(Color.WHITE); tombol.textSize = 26f; tombol.gravity = Gravity.CENTER; tombol.setOnClickListener { if (!adaIzin()) { startActivity(Intent("android.settings.ACTION" + g + "NOTIFICATION" + g + "LISTENER" + g + "SETTINGS")); } else if (kontrol?.playbackState?.state == 3) { kontrol?.transportControls?.pause(); } else { kontrol?.transportControls?.play(); }; }; barisMusik.addView(tombol, LinearLayout.LayoutParams(dp(44), dp(48))); val sesudah = TextView(this); sesudah.text = "⏭"; sesudah.setTextColor(Color.WHITE); sesudah.textSize = 20f; sesudah.gravity = Gravity.CENTER; sesudah.setOnClickListener { kontrol?.transportControls?.skipToNext(); }; barisMusik.addView(sesudah, LinearLayout.LayoutParams(dp(40), dp(48))); bar.addView(barisMusik); garis = Garis(this); val ukuranGaris = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(16)); ukuranGaris.topMargin = dp(6); bar.addView(garis, ukuranGaris); val barisWaktu = LinearLayout(this); barisWaktu.orientation = LinearLayout.HORIZONTAL; waktuKiri = TextView(this); waktuKiri.setTextColor(Color.GRAY); waktuKiri.textSize = 11f; barisWaktu.addView(waktuKiri, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)); waktuKanan = TextView(this); waktuKanan.setTextColor(Color.GRAY); waktuKanan.textSize = 11f; waktuKanan.gravity = Gravity.END; barisWaktu.addView(waktuKanan); bar.addView(barisWaktu); bar.setOnClickListener { if (!adaIzin()) startActivity(Intent("android.settings.ACTION" + g + "NOTIFICATION" + g + "LISTENER" + g + "SETTINGS")); }; root.addView(bar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.BOTTOM; leftMargin = dp(16); rightMargin = dp(16); bottomMargin = dp(16); }); setContentView(root); kartu.animate().alpha(1f).translationY(0f).setDuration(600).setInterpolator(DecelerateInterpolator()).start(); bar.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(150).setInterpolator(DecelerateInterpolator()).start(); }; override fun onResume() { super.onResume(); window.insetsController?.let { it.hide(WindowInsets.Type.systemBars()); it.systemBarsBehavior = 2; }; handler.post(update); pasangStik(this); }; override fun onPause() { super.onPause(); handler.removeCallbacks(update); }; @Deprecated("Deprecated") override fun onBackPressed() { }; }
fun pasangStik(a: Activity){
val d = a.window.decorView as android.view.ViewGroup
if(d.findViewWithTag<View>("stik") == null){
val v = StickView(a)
v.tag = "stik"
v.isClickable = false
v.isFocusable = false
d.addView(v, android.view.ViewGroup.LayoutParams(0.minus(1), 0.minus(1)))
}
}
class StickView(c: Context): View(c){
val p = Paint().apply{
color = Color.WHITE
strokeWidth = 6f
strokeCap = Paint.Cap.ROUND
style = Paint.Style.STROKE
isAntiAlias = true
}
val gg = Paint().apply{
color = Color.rgb(80, 80, 80)
strokeWidth = 3f
isAntiAlias = true
}
val t0 = System.currentTimeMillis()
fun l(cv: Canvas, x1: Float, y1: Float, x2: Float, y2: Float){
cv.drawLine(x1, y1, x2, y2, p)
}
fun kaki(cv: Canvas, x: Float, y: Float, ayun: Float, tekuk: Float){
val lututX = x.plus(ayun.times(18f))
val lututY = y.plus(24f).minus(tekuk.times(14f))
val kakiX = x.plus(ayun.times(34f)).minus(tekuk.times(16f))
val kakiY = y.plus(48f).minus(tekuk.times(30f))
l(cv, x, y, lututX, lututY)
l(cv, lututX, lututY, kakiX, kakiY)
}
fun kucing(cv: Canvas, x: Float, gr: Float, ph: Float, lompat: Float){
val tekuk = if(lompat > 12f) 1f else 0f
val badanY = gr.minus(56f).minus(lompat).plus(kotlin.math.abs(sin(ph)).times(4f))
cv.drawOval(RectF(x.minus(48f), badanY.minus(24f), x.plus(48f), badanY.plus(24f)), p)
val kepalaX = x.plus(58f)
val kepalaY = badanY.minus(20f)
cv.drawCircle(kepalaX, kepalaY, 21f, p)
l(cv, kepalaX.minus(14f), kepalaY.minus(14f), kepalaX.minus(18f), kepalaY.minus(34f))
l(cv, kepalaX.minus(18f), kepalaY.minus(34f), kepalaX.minus(2f), kepalaY.minus(20f))
l(cv, kepalaX.plus(8f), kepalaY.minus(18f), kepalaX.plus(12f), kepalaY.minus(36f))
l(cv, kepalaX.plus(12f), kepalaY.minus(36f), kepalaX.plus(20f), kepalaY.minus(14f))
cv.drawCircle(kepalaX.plus(8f), kepalaY.minus(3f), 2.5f, p)
l(cv, kepalaX.plus(16f), kepalaY.plus(6f), kepalaX.plus(34f), kepalaY.plus(2f))
l(cv, kepalaX.plus(16f), kepalaY.plus(10f), kepalaX.plus(34f), kepalaY.plus(14f))
val goyang = sin(ph.times(0.7f)).times(10f)
l(cv, x.minus(46f), badanY.minus(8f), x.minus(72f), badanY.minus(26f).plus(goyang))
l(cv, x.minus(72f), badanY.minus(26f).plus(goyang), x.minus(88f), badanY.minus(52f).plus(goyang.times(1.6f)))
kaki(cv, x.plus(34f), badanY.plus(16f), sin(ph), tekuk)
kaki(cv, x.plus(24f), badanY.plus(16f), sin(ph.plus(3.14f)), tekuk)
kaki(cv, x.minus(34f), badanY.plus(16f), sin(ph.plus(3.14f)), tekuk)
kaki(cv, x.minus(24f), badanY.plus(16f), sin(ph), tekuk)
}
fun kaktus(cv: Canvas, x: Float, gr: Float){
l(cv, x, gr, x, gr.minus(64f))
l(cv, x, gr.minus(38f), x.minus(20f), gr.minus(38f))
l(cv, x.minus(20f), gr.minus(38f), x.minus(20f), gr.minus(56f))
l(cv, x, gr.minus(48f), x.plus(20f), gr.minus(48f))
l(cv, x.plus(20f), gr.minus(48f), x.plus(20f), gr.minus(68f))
}
override fun onDraw(cv: Canvas){
super.onDraw(cv)
val w = width.toFloat()
val h = height.toFloat()
val gr = h.times(0.68f)
cv.drawLine(35f, gr, w.minus(35f), gr, gg)
val t = System.currentTimeMillis().minus(t0).toFloat().rem(90000f)
val tempuh = t.div(6f).plus(t.times(t).div(300000f))
val geser = tempuh.rem(90f)
for(i in 0..14){
val gx = i.times(90f).minus(geser)
cv.drawLine(gx, gr.plus(14f), gx.plus(34f), gr.plus(14f), gg)
}
val kucingX = w.times(0.32f)
val putaran = w.plus(320f)
val kaktusX = w.plus(60f).minus(tempuh.rem(putaran))
val jarak = kaktusX.minus(kucingX)
val lompat = if(jarak > 0f && jarak < 240f) sin(240f.minus(jarak).div(240f).times(3.14f)).times(105f) else 0f
kaktus(cv, kaktusX, gr)
kucing(cv, kucingX, gr, tempuh.div(14f), lompat)
postInvalidateDelayed(16L)
}
}
