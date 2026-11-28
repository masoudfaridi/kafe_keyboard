package tribixbite.cleverkeys.kafe

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import tribixbite.cleverkeys.theme.LookPreview
import java.lang.ref.WeakReference

/**
 * Kafe Keyboard: draws the key-press preview on the keyboard window's overlay instead of
 * inside the keyboard view.
 *
 * Inside the keyboard view the preview is clamped to the view's top edge, so the top row's
 * bubble was pushed down onto the key, under the finger, and could not rise over the
 * suggestion bar. On the root view's [android.view.ViewOverlay] the same drawing (CleverKeys'
 * own `drawKeyPreview`, handed over as a lambda) is only clamped to the window's top, so it
 * rises over the toolbar strip. Nothing is laid out or added to the view tree.
 *
 * The window's top (the top of the toolbar strip) is a hard limit: Android crops everything a
 * keyboard draws, its child windows included, to the keyboard window (tried 2026-11-28: a
 * PopupWindow and an attached-dialog window both reached above it in their frames and were
 * cropped). Going higher needs a taller keyboard window, i.e. CleverKeysService.onComputeInsets.
 *
 * How high the bubble rises above its key ([lift]) and how much it is enlarged ([scale]) are
 * Kafe settings (Settings, Kafe block). Hooked from two lines in Keyboard2View.onDraw
 * ([beginFrame], [post]).
 */
object KafeKeyPreview {
    private const val PREFS = "kafe_key_preview"
    private const val KEY_LIFT = "lift_percent"
    private const val KEY_SCALE = "scale_percent"

    /** Rise above the key, in % of the key height. */
    const val DEFAULT_LIFT = 50
    const val MAX_LIFT = 150
    /** Enlargement of the look's preview, in %. */
    const val DEFAULT_SCALE = 120
    const val MIN_SCALE = 80
    const val MAX_SCALE = 180

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.createDeviceProtectedStorageContext()
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun liftPercent(context: Context) = prefs(context).getInt(KEY_LIFT, DEFAULT_LIFT).coerceIn(0, MAX_LIFT)
    fun scalePercent(context: Context) = prefs(context).getInt(KEY_SCALE, DEFAULT_SCALE).coerceIn(MIN_SCALE, MAX_SCALE)
    fun setLiftPercent(context: Context, v: Int) = prefs(context).edit().putInt(KEY_LIFT, v.coerceIn(0, MAX_LIFT)).apply()
    fun setScalePercent(context: Context, v: Int) = prefs(context).edit().putInt(KEY_SCALE, v.coerceIn(MIN_SCALE, MAX_SCALE)).apply()

    private var lift = DEFAULT_LIFT / 100f
    private var scale = DEFAULT_SCALE / 100f
    private var listening = false
    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { p, _ ->
        lift = p.getInt(KEY_LIFT, DEFAULT_LIFT).coerceIn(0, MAX_LIFT) / 100f
        scale = p.getInt(KEY_SCALE, DEFAULT_SCALE).coerceIn(MIN_SCALE, MAX_SCALE) / 100f
    }

    private fun loadSettings(context: Context) {
        if (listening) return
        listening = true
        val p = prefs(context)
        prefListener.onSharedPreferenceChanged(p, null)
        p.registerOnSharedPreferenceChangeListener(prefListener)
    }

    private var host = WeakReference<View>(null)
    private var drawer: ((Canvas, Float) -> Unit)? = null
    private var keyHeight = 0f

    /** The look's preview, enlarged by Kafe's setting. */
    fun sized(preview: LookPreview): LookPreview = preview.copy(
        widthScale = preview.widthScale * scale,
        heightScale = preview.heightScale * scale,
        labelScale = preview.labelScale * scale,
    )

    /** Start of a keyboard frame: forget the last frame's preview. */
    fun beginFrame(view: View) {
        if (drawer != null && host.get() === view) {
            drawer = null
            overlayDrawable.invalidateSelf()
        }
    }

    /**
     * Hands this frame's preview to the overlay. [draw] receives the overlay canvas and the
     * vertical offset to add to the key's y (the keyboard's position in the window, minus the
     * lift). Returns false when no overlay is available; the caller then draws the preview
     * itself, as before.
     */
    fun post(view: View, keyH: Float, draw: (Canvas, Float) -> Unit): Boolean {
        loadSettings(view.context)
        host = WeakReference(view)
        drawer = draw
        keyHeight = keyH
        return postToOverlay(view)
    }

    // ---- Overlay -------------------------------------------------------------------------

    private val overlayDrawable = OverlayPreview()
    private var attachedRoot = WeakReference<ViewGroup>(null)

    private fun postToOverlay(view: View): Boolean {
        val root = view.rootView as? ViewGroup ?: return false
        if (root === view) return false
        if (attachedRoot.get() !== root) {
            attachedRoot.get()?.overlay?.remove(overlayDrawable)
            root.overlay.add(overlayDrawable)
            attachedRoot = WeakReference(root)
        }
        overlayDrawable.invalidateSelf()
        return true
    }

    private class OverlayPreview : Drawable() {
        private val viewPos = IntArray(2)
        private val rootPos = IntArray(2)

        override fun draw(canvas: Canvas) {
            val draw = drawer ?: return
            val view = host.get() ?: return
            val root = attachedRoot.get() ?: return
            if (bounds.width() != root.width || bounds.height() != root.height) {
                setBounds(0, 0, root.width, root.height)
            }
            view.getLocationInWindow(viewPos)
            root.getLocationInWindow(rootPos)
            val dx = (viewPos[0] - rootPos[0]).toFloat()
            val dy = (viewPos[1] - rootPos[1]).toFloat() - keyHeight * lift
            canvas.save()
            canvas.translate(dx, 0f)
            draw(canvas, dy)
            canvas.restore()
        }

        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(colorFilter: ColorFilter?) {}
        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}
