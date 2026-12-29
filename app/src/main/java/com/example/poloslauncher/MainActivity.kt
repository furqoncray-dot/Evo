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
class C(var x: Float, var y: Float, var e: Float, var sp: Float, var sz: Float, var sn: Float, var hue: Float, var a: Float)
class EvoView(c: Context) : View(c) {
val p = Paint()
val foods = ArrayList<FloatArray>()
val creatures = ArrayList<C>()
val warna = intArrayOf(Color.rgb(154,90,40), Color.rgb(110,110,120), Color.rgb(90,130,70), Color.rgb(130,90,160), Color.rgb(180,80,80), Color.rgb(70,120,160), Color.rgb(190,160,70), Color.rgb(80,70,60))
override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
if (creatures.isEmpty()) {
repeat(8) { i ->
creatures.add(C(w.times(0.2f.plus(i.mod(4).times(0.2f))), h.times(0.3f.plus(i.div(4).times(0.35f))), 9999f, 1.8f.plus(rnd()), 42f, 900f, i.toFloat(), rnd().times(6.28f)))
}
repeat(60) {
foods.add(floatArrayOf(rnd().times(w.toFloat()), rnd().times(h.toFloat())))
}
}
}
fun update() {
if (width == 0) return
for (c in creatures) {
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
c.x = c.x.plus(cos(c.a).times(c.sp))
c.y = c.y.plus(sin(c.a).times(c.sp))
if (bd < c.sz.plus(9f)) {
foods.remove(best)
c.sz = Math.min(95f, c.sz.plus(5f))
}
}
if (c.sz > 34f) c.sz = c.sz.minus(0.006f)
}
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
canvas.drawCircle(f[0], f[1], 18f, p)
p.color = Color.rgb(255, 220, 120)
canvas.drawCircle(f[0], f[1], 7f, p)
}
for (c in creatures) {
p.color = warna[c.hue.toInt().mod(8)]
repeat(16) { i ->
val ang = i.times(0.4f)
canvas.drawCircle(c.x.plus(cos(ang).times(c.sz)), c.y.plus(sin(ang).times(c.sz)), c.sz.div(3.5f), p)
}
canvas.drawCircle(c.x, c.y, c.sz, p)
val ex = c.x.plus(cos(c.a).times(c.sz.div(3f)))
val ey = c.y.plus(sin(c.a).times(c.sz.div(3f))).minus(c.sz.div(5f))
p.color = Color.WHITE
canvas.drawCircle(ex, ey, c.sz.div(3f), p)
canvas.drawCircle(c.x.minus(c.sz.div(2f)), c.y.plus(c.sz.div(3f)), c.sz.div(6f), p)
canvas.drawCircle(c.x.plus(c.sz.div(2f)), c.y.plus(c.sz.div(3f)), c.sz.div(6f), p)
p.color = Color.BLACK
canvas.drawCircle(ex.plus(cos(c.a).times(c.sz.div(8f))), ey.plus(sin(c.a).times(c.sz.div(8f))), c.sz.div(7f), p)
canvas.drawCircle(c.x.minus(c.sz.div(2f)), c.y.plus(c.sz.div(3f)), c.sz.div(12f), p)
canvas.drawCircle(c.x.plus(c.sz.div(2f)), c.y.plus(c.sz.div(3f)), c.sz.div(12f), p)
}
p.color = Color.WHITE
p.textSize = 38f
canvas.drawText("8 Monster", 28f, 58f, p)
p.textSize = 34f
canvas.drawText("Sentuh layar buat jatihin biji", 28f, 108f, p)
invalidate()
}
override fun onTouchEvent(ev: MotionEvent): Boolean {
foods.add(floatArrayOf(ev.x, ev.y))
return true
}
}
