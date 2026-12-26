package cx.ring.adapters

import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat

internal fun View.applyMessageBubbleCorners(
    @DrawableRes templateResId: Int,
    uniformCorners: Boolean
): Drawable? {
    // Rebinding a file row can reuse the layered card installed by bindChatRow.
    // Keep its tail and padding, and only change radii on single shape backgrounds.
    val bubble = background?.mutate() ?: return null
    if (bubble !is GradientDrawable) return bubble
    val template = ContextCompat.getDrawable(context, templateResId) as? GradientDrawable ?: return bubble

    // Some Android versions try to clone a null array for uniform corners.
    val radii = if (uniformCorners) null else template.cornerRadii
    if (radii == null) {
        bubble.cornerRadius = template.cornerRadius
    } else {
        bubble.cornerRadii = radii
    }
    return bubble
}
