package com.exodash

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import kotlin.random.Random

/**
 * Fundo do painel direito do EXODASH.
 * - 05:00 as 18:00 -> ceu de dia (gradiente azul claro -> azul profundo)
 * - 18:00 as 05:00 -> ceu estrelado (fundo escuro + estrelas com seed fixa)
 *
 * Sem rede, sem dependencia externa. Troca automatica por hora do sistema.
 */
class SkyBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paintCeu = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintEstrela = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    // Estrelas geradas uma vez com seed fixa (nao piscam entre frames)
    private data class Estrela(val x: Float, val y: Float, val raio: Float, val alpha: Int)
    private var estrelas: List<Estrela> = emptyList()
    private var ultimoModo: Boolean? = null // true = dia, false = noite

    // Cores do ceu de dia (topo -> base)
    private val diaTopo = Color.parseColor("#4A90D9")
    private val diaBase = Color.parseColor("#0A1A2F")

    // Cores do ceu noturno
    private val noiteTopo = Color.parseColor("#050510")
    private val noiteBase = Color.parseColor("#0A0A1A")

    init {
        gerarEstrelas()
    }

    private fun gerarEstrelas() {
        val rnd = Random(42L) // seed fixa
        val lista = mutableListOf<Estrela>()
        for (i in 0 until 120) {
            lista.add(
                Estrela(
                    x = rnd.nextFloat(),
                    y = rnd.nextFloat(),
                    raio = 0.6f + rnd.nextFloat() * 1.4f,
                    alpha = 120 + rnd.nextInt(135)
                )
            )
        }
        estrelas = lista
    }

    private fun ehDia(): Boolean {
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return hora in 5..17 // 05:00 ate 17:59 = dia
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val dia = ehDia()
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        if (dia) {
            paintCeu.shader = LinearGradient(
                0f, 0f, 0f, h,
                diaTopo, diaBase,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, paintCeu)
            paintCeu.shader = null
        } else {
            paintCeu.shader = LinearGradient(
                0f, 0f, 0f, h,
                noiteTopo, noiteBase,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, paintCeu)
            paintCeu.shader = null

            // Desenha estrelas
            for (e in estrelas) {
                paintEstrela.alpha = e.alpha
                canvas.drawCircle(e.x * w, e.y * h, e.raio, paintEstrela)
            }
        }
    }

    /**
     * Chame periodicamente (ex: a cada minuto) para redesenhar se mudou dia/noite.
     */
    fun atualizarSeNecessario() {
        val dia = ehDia()
        if (ultimoModo != dia) {
            ultimoModo = dia
            invalidate()
        }
    }
}