package com.mangareader.app.ui.reader

import kotlin.math.max

internal const val MAX_ZOOM = 5f
internal const val DOUBLE_TAP_ZOOM = 2.5f

/**
 * Nova translação para que o ponto [focus] (distância até o ponto de referência da ampliação)
 * continue sob os dedos quando o zoom muda pelo fator [ratio] (zoom novo / zoom antigo).
 */
internal fun focusedTranslation(translation: Float, focus: Float, ratio: Float): Float =
    focus * (1f - ratio) + translation * ratio

internal fun clampTranslation(value: Float, maxAbs: Float): Float = value.coerceIn(-maxAbs, maxAbs)

/** Resolução pedida ao decodificar (múltiplo do tamanho da tela): mais nítida quando há zoom. */
internal fun zoomQuality(zoom: Float): Float = if (zoom > 1.4f) 3f else 1.5f

/** Duração da animação do zoom por toque duplo. */
internal const val ZOOM_ANIMATION_MS = 220

/** Para onde o toque duplo leva: volta ao ajuste se já houver zoom, senão vai para [DOUBLE_TAP_ZOOM]. */
internal fun doubleTapScale(current: Float): Float = if (current > 1.05f) 1f else DOUBLE_TAP_ZOOM

/** Até onde o conteúdo pode ser arrastado, a partir do centro e para cada lado, com zoom [scale]. */
internal fun maxPan(content: Float, viewport: Float, scale: Float): Float =
    max(0f, (content * scale - viewport) / 2f)

/**
 * Mantém a janela visível dentro da área da tela quando a ampliação parte do canto superior esquerdo:
 * o deslocamento fica entre `viewport * (1 - scale)` (borda oposta) e 0 (canto).
 */
internal fun clampToWindow(offset: Float, viewport: Float, scale: Float): Float =
    offset.coerceIn(viewport * (1f - scale), 0f)

/** Resultado de arrastar a janela: o novo deslocamento e o que sobrou além dos limites. */
internal data class PanResult(val offset: Float, val overflow: Float)

/**
 * Soma [delta] ao deslocamento e devolve também o que passou do limite. Na rolagem contínua, essa sobra é
 * o que deve rolar a lista (em pixels da tela; dividir por [scale] dá os pixels da lista).
 */
internal fun panWithinWindow(offset: Float, delta: Float, viewport: Float, scale: Float): PanResult {
    val target = offset + delta
    val clamped = clampToWindow(target, viewport, scale)
    return PanResult(clamped, target - clamped)
}
