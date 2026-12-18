package cx.ring.services

import android.app.Application
import android.content.Context
import net.jami.model.AccountCreationModel
import net.jami.services.AccountService
import net.jami.services.DeviceRuntimeService
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28])
class LanQiaoPresetTest {
    @Test fun localNodeAndManualOverride() {
        val ctx = RuntimeEnvironment.getApplication()
        val prefs = ctx.getSharedPreferences("ring_settings",Context.MODE_PRIVATE)
        val account = mock(AccountService::class.java)
        val device = mock(DeviceRuntimeService::class.java)
        fun load() = SharedPreferencesServiceImpl(ctx,account,device).settings
        prefs.edit().clear().commit()
        assertFalse(AccountCreationModel().isPush)
        val clean=load()
        assertTrue(clean.enablePermanentService)
        assertFalse(clean.enablePushNotifications)
        assertFalse(clean.enableLinkPreviews)
        prefs.edit().clear().putBoolean("push_notifs",true).putBoolean("persistent_notif",false).commit()
        val upgraded=load()
        assertTrue(upgraded.enablePermanentService)
        assertFalse(upgraded.enablePushNotifications)
        prefs.edit().putBoolean("persistent_notif",false).commit()
        assertFalse(load().enablePermanentService)
    }
}
