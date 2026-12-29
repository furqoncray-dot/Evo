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
strokeWidth = 7f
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
fun sisi(cv: Canvas, x: Float, gr: Float, f: Float, ph: Float, push: Boolean, jatuh: Float){
cv.save()
cv.translate(x, gr)
cv.rotate(0f.minus(f).times(jatuh).times(75f))
cv.translate(0f.minus(x), 0f.minus(gr))
val bob = if(push) 0f else kotlin.math.abs(sin(ph)).times(9f)
val condong = if(push) f.times(14f) else f.times(6f).plus(sin(ph.times(2f)).times(3f))
val hipY = gr.minus(62f).minus(bob)
val shX = x.plus(condong)
val shY = gr.minus(114f).minus(bob.times(1.2f))
cv.drawCircle(shX.plus(f.times(7f)), shY.minus(30f), 20f, p)
l(cv, shX, shY, x, hipY)
if(push){
l(cv, x, hipY, x.minus(f.times(24f)), gr.minus(30f))
l(cv, x.minus(f.times(24f)), gr.minus(30f), x.minus(f.times(46f)), gr)
l(cv, x, hipY, x.plus(f.times(18f)), gr.minus(28f))
l(cv, x.plus(f.times(18f)), gr.minus(28f), x.plus(f.times(28f)), gr)
l(cv, shX, shY, x.plus(f.times(38f)), gr.minus(108f))
l(cv, x.plus(f.times(38f)), gr.minus(108f), x.plus(f.times(62f)), gr.minus(126f))
l(cv, shX, shY, x.plus(f.times(38f)), gr.minus(92f))
l(cv, x.plus(f.times(38f)), gr.minus(92f), x.plus(f.times(62f)), gr.minus(94f))
}else{
val s = sin(ph)
val s2 = sin(ph.plus(3.14f))
l(cv, x, hipY, x.plus(s.times(30f)), gr.minus(34f).minus(kotlin.math.max(0f, cos(ph)).times(20f)))
l(cv, x.plus(s.times(30f)), gr.minus(34f).minus(kotlin.math.max(0f, cos(ph)).times(20f)), x.plus(s.times(46f)), gr.minus(kotlin.math.max(0f, sin(ph.plus(1.2f))).times(28f)))
l(cv, x, hipY, x.plus(s2.times(30f)), gr.minus(34f).minus(kotlin.math.max(0f, cos(ph.plus(3.14f))).times(20f)))
l(cv, x.plus(s2.times(30f)), gr.minus(34f).minus(kotlin.math.max(0f, cos(ph.plus(3.14f))).times(20f)), x.plus(s2.times(46f)), gr.minus(kotlin.math.max(0f, sin(ph.plus(4.34f))).times(28f)))
l(cv, shX, shY, shX.plus(s2.times(24f)), shY.plus(30f))
l(cv, shX.plus(s2.times(24f)), shY.plus(30f), shX.plus(s2.times(38f)), shY.plus(52f).minus(kotlin.math.abs(s).times(8f)))
l(cv, shX, shY, shX.plus(s.times(24f)), shY.plus(30f))
l(cv, shX.plus(s.times(24f)), shY.plus(30f), shX.plus(s.times(38f)), shY.plus(52f).minus(kotlin.math.abs(s2).times(8f)))
}
cv.restore()
}
override fun onDraw(cv: Canvas){
super.onDraw(cv)
val w = width.toFloat()
val h = height.toFloat()
val gr = h.times(0.68f)
cv.drawLine(35f, gr, w.minus(35f), gr, gg)
val t = System.currentTimeMillis().minus(t0).rem(9000L).toFloat()
if(t < 2000f){
val k = t.div(2000f)
sisi(cv, 0f.minus(60f).plus(w.div(2f).plus(60f).times(k)), gr, 1f, t.div(110f), false, 0f)
}else if(t < 4600f){
val k = t.minus(2000f).div(2600f)
sisi(cv, w.div(2f).minus(w.div(2f).minus(110f).times(k)), gr, 0f.minus(1f), t.div(110f), false, 0f)
}else if(t < 5600f){
val k = t.minus(4600f).div(1000f)
sisi(cv, 110f, gr, 0f.minus(1f), 0f, true, sin(k.times(1.57f)))
}else if(t < 6200f){
val k = t.minus(5600f).div(600f)
sisi(cv, 110f, gr, 0f.minus(1f), 0f, true, 1f.minus(k))
}else{
val k = t.minus(6200f).div(2800f)
sisi(cv, 110f.plus(w.minus(40f).times(k)), gr, 1f, t.div(110f), false, 0f)
}
postInvalidateDelayed(16L)
}
}
