package cx.ring.adapters

import android.app.Application
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import cx.ring.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28, 34])
class AttachmentBubbleTest {
    @Test fun recycledFileCardsKeepTheirLayeredBackground() {
        val controller = Robolectric.buildActivity(AppCompatActivity::class.java)
        controller.get().setTheme(R.style.AppTheme)
        controller.setup()
        try {
            val inflater = controller.get().layoutInflater
            for ((layout, background) in listOf(
                R.layout.item_conv_file_peer to R.drawable.lq_incoming_card,
                R.layout.item_conv_file_me to R.drawable.lq_card
            )) {
                val row = inflater.inflate(layout, null)
                val card = row.findViewById<View>(R.id.fileInfoLayout)
                assertTrue(card.background is GradientDrawable)
                repeat(4) {
                    card.applyMessageBubbleCorners(R.drawable.textmsg_bg_in_first, false)
                    card.setBackgroundResource(background)
                    assertTrue(card.background is LayerDrawable)
                    card.applyMessageBubbleCorners(R.drawable.textmsg_bg_in, true)
                    assertTrue(card.background is LayerDrawable)
                }
            }
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
