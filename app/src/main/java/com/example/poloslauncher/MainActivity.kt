package com.example.poloslauncher
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
class MainActivity : Activity() {
override fun onCreate(b: Bundle?) {
super.onCreate(b)
setContentView(EvoView(this))
}
}
fun rnd(): Float = Math.random().toFloat()
fun mut(v: Float): Float = v.times(0.85f.plus(rnd().times(0.3f)))
class C(var x: Float, var y: Float, var e: Float, var sp: Float, var sz: Float, var sn: Float, var hue: Float, var a: Float)
class EvoView(c: Context) : View(c) {
val p = Paint()
val foods = ArrayList<FloatArray>()
val creatures = ArrayList<C>()
var births = 0
override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
if (creatures.isEmpty()) {
repeat(35) {
creatures.add(C(rnd().times(w.toFloat()), rnd().times(h.toFloat()), 70f, 1f.plus(rnd().times(2f)), 12f.plus(rnd().times(8f)), 90f.plus(rnd().times(160f)), rnd().times(360f), rnd().times(6.28f)))
}
repeat(110) {
foods.add(floatArrayOf(rnd().times(w.toFloat()), rnd().times(h.toFloat())))
}
}
}
fun update() {
if (width == 0) return
if (foods.size < 140 && rnd() < 0.45f) {
foods.add(floatArrayOf(rnd().times(width.toFloat()), rnd().times(height.toFloat())))
}
val babies = ArrayList<C>()
val it = creatures.iterator()
while (it.hasNext()) {
val c = it.next()
var best: FloatArray? = null
var bd = c.sn
for (f in foods) {
val dx = f[0].minus(c.x)
val dy = f[1].minus(c.y)
val d = sqrt(dx.times(dx).plus(dy.times(dy)))
if (d < bd) {
bd = d
best = f
}
}
if (best != null) {
c.a = atan2(best[1].minus(c.y), best[0].minus(c.x))
} else {
c.a = c.a.plus(rnd().minus(0.5f).times(0.45f))
}
c.x = c.x.plus(cos(c.a).times(c.sp))
c.y = c.y.plus(sin(c.a).times(c.sp))
if (c.x < 0f) { c.x = 0f; c.a = c.a.plus(3.14f) }
if (c.y < 0f) { c.y = 0f; c.a = c.a.plus(3.14f) }
if (c.x > width.toFloat()) { c.x = width.toFloat(); c.a = c.a.plus(3.14f) }
if (c.y > height.toFloat()) { c.y = height.toFloat(); c.a = c.a.plus(3.14f) }
c.e = c.e.minus(0.035f.plus(c.sp.times(0.022f)).plus(c.sz.times(0.004f)))
if (c.sz > 12f) c.sz = c.sz.minus(0.004f)
if (best != null && bd < c.sz.plus(9f)) {
foods.remove(best)
c.e = c.e.plus(38f)
c.sz = Math.min(42f, c.sz.plus(1.4f))
}
if (c.e > 115f && creatures.size.plus(babies.size) < 170) {
c.e = 58f
babies.add(C(c.x, c.y, 58f, mut(c.sp).coerceIn(0.5f, 5f), mut(c.sz).coerceIn(10f, 24f), mut(c.sn).coerceIn(40f, 430f), c.hue.plus(rnd().minus(0.5f).times(36f)).mod(360f), c.a))
births++
}
if (c.e <= 0f) it.remove()
}
creatures.addAll(babies)
}
override fun onDraw(canvas: Canvas) {
update()
canvas.drawColor(Color.rgb(10, 18, 28))
p.color = Color.rgb(5, 10, 16)
var tx = 0f
while (tx < width.toFloat()) {
canvas.drawRect(tx, 0f, tx.plus(34f), height.toFloat(), p)
tx = tx.plus(150f)
}
for (f in foods) {
p.color = Color.argb(70, 255, 190, 60)
canvas.drawCircle(f[0], f[1], 16f, p)
p.color = Color.rgb(255, 220, 120)
canvas.drawCircle(f[0], f[1], 6f, p)
}
for (c in creatures) {
if (c.sz > 28f) p.color = Color.rgb(93, 52, 24) else p.color = Color.rgb(154, 90, 40)
repeat(14) { i ->
val ang = i.times(0.45f)
canvas.drawCircle(c.x.plus(cos(ang).times(c.sz)), c.y.plus(sin(ang).times(c.sz)), c.sz.div(3.5f), p)
}
canvas.drawCircle(c.x, c.y, c.sz, p)
val ex = c.x.plus(cos(c.a).times(c.sz.div(3f)))
val ey = c.y.plus(sin(c.a).times(c.sz.div(3f))).minus(c.sz.div(5f))
p.color = Color.WHITE
canvas.drawCircle(ex, ey, c.sz.div(3f), p)
p.color = Color.BLACK
canvas.drawCircle(ex.plus(cos(c.a).times(c.sz.div(8f))), ey.plus(sin(c.a).times(c.sz.div(8f))), c.sz.div(7f), p)
}
p.color = Color.WHITE
p.textSize = 42f
canvas.drawText("Populasi " + creatures.size + " Lahir " + births, 28f, 58f, p)
p.textSize = 34f
canvas.drawText("Sentuh layar buat tabur biji", 28f, 108f, p)
invalidate()
}
override fun onTouchEvent(ev: MotionEvent): Boolean {
repeat(6) {
foods.add(floatArrayOf(ev.x.plus(rnd().minus(0.5f).times(120f)), ev.y.plus(rnd().minus(0.5f).times(120f))))
}
return true
}
}
