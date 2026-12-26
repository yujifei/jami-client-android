package net.jami.model

import net.jami.model.interaction.DataTransfer
import net.jami.model.interaction.TextMessage
import org.junit.Assert.*
import org.junit.Test

class NotificationTest {
    private fun chat(id: String) = Conversation("a", Uri(Uri.SWARM_SCHEME, id), Conversation.Mode.OneToOne)

    private fun message(c: Conversation, id: String, incoming: Boolean, remote: Boolean = false,
                        parent: String? = null): TextMessage {
        val m = TextMessage("b", "a", 100L, c, id, incoming)
        m.setSwarmInfo(c.uri.rawRingId, id, parent)
        m.fromOtherDevice = remote
        c.addSwarmElement(m, true)
        return m
    }

    @Test fun countSameTimestampAndRespectReadBoundary() {
        val c = chat("one")
        message(c, "first", true)
        message(c, "next", true, parent = "first")
        assertEquals(2, c.unreadTextMessages.size)
        c.readMessages()
        assertTrue(c.unreadTextMessages.isEmpty())
        message(c, "local", false, parent = "next")
        assertTrue(c.unreadTextMessages.isEmpty())
    }

    @Test fun otherDeviceUsesSharedHistoryAndLocalMessagesStaySilent() {
        val c = chat("primary")
        val other = chat("other")
        c.attachPersonalTimeline(c)
        other.attachPersonalTimeline(c)
        message(c, "1", false)
        assertTrue(c.unreadTextMessages.isEmpty())
        message(other, "2", false, true)
        assertEquals("2", other.unreadTextMessages.lastEntry()?.value?.body)
        assertEquals(1, c.unreadTextMessages.size)
        c.isVisible = true
        message(other, "3", false, true)
        assertTrue(other.unreadTextMessages.isEmpty())
    }

    @Test fun filesAreCountedAndDismissedMessagesStayDismissed() {
        val c = chat("one")
        val file = DataTransfer("file", "a", "b", "photo.jpg", false, 1L, 1, 0)
        file.setSwarmInfo("one","photo",null)
        c.addSwarmElement(file, true)
        assertEquals(1, c.unreadTextMessages.size)
        file.isNotified = true
        assertTrue(c.unreadTextMessages.isEmpty())
    }
}
