package net.jami.services
import net.jami.model.*
import net.jami.smartlist.ConversationFilter
import org.junit.Test
import org.junit.Assert.*

class PersonalContactTest {
    private val id = "a".repeat(40)
    private fun account(key: String = id, type: String = AccountConfig.ACCOUNT_TYPE_JAMI) =
        Account("local", mapOf(ConfigKey.ACCOUNT_USERNAME.key to key, ConfigKey.ACCOUNT_TYPE.key to type),
            emptyList(), mapOf(ConfigKey.ACCOUNT_REGISTRATION_STATUS.key to "REGISTERED",
            ConfigKey.ACCOUNT_REGISTERED_NAME.key to "sample")).apply { setHistoryLoaded() }

    @Test fun emptyListShowsMeWithoutCreatingContact() {
        val a = account()
        val me = a.personalRows(emptyList()).single()
        assertTrue(me.contacts.single().isUser)
        assertEquals(id, me.uri.rawRingId)
        assertTrue(ConversationFilter.Contacts.matches(me))
        assertFalse(ConversationFilter.Groups.matches(me))
        assertFalse(ConversationFilter.Feeds.matches(me))
        assertTrue(a.getConversations().isEmpty())
        assertTrue(a.contacts.isEmpty())
        assertSame(me, a.personalRows(emptyList()).single())
        for (query in listOf("自己", "我", "Sample", id)) assertSame(me, a.personalRows(emptyList(),query).single())
        assertTrue(a.personalRows(emptyList(),"someone").isEmpty())
    }

    @Test fun keepHistoryAndGroupAndPeer() {
        val a = account()
        val placeholder = a.personalRows(emptyList()).single()
        val group = a.newSwarm("group", Conversation.Mode.InvitesOnly)
        group.addContact(a.getContactFromCache(id), MemberRole.MEMBER)
        val peer = a.getByKey(Uri.fromId("b".repeat(40)))
        val actual = a.newSwarm("saved", Conversation.Mode.OneToOne)
        actual.addContact(a.getContactFromCache(id), MemberRole.MEMBER)
        val rows = a.personalRows(listOf(peer, placeholder, group, actual, actual))
        assertSame(actual,rows.first())
        assertEquals(listOf(actual,peer,group),rows)
        assertEquals(listOf(actual,peer),rows.filter(ConversationFilter.Contacts::matches))
        assertEquals(listOf(group),rows.filter(ConversationFilter.Groups::matches))
    }

    @Test fun realAccountStreamReplacesPlaceholderAndResolvesTap() {
        val a = account()
        val rows = a.getConversationsSubject().map { a.personalRows(it) }.test()
        val target = rows.values().last().single()
        assertFalse(target.isSwarm)
        val waiting = a.selfConversation(id).test()
        val actual = a.newSwarm("reused", Conversation.Mode.OneToOne)
        actual.addContact(a.getContactFromCache(target.uri), MemberRole.MEMBER)
        a.conversationStarted(actual)
        waiting.assertComplete().assertValue(actual)
        rows.assertNoErrors()
        assertSame(actual,rows.values().last().single())
        assertSame(actual,a.selfConversation(id).blockingGet())
        assertTrue(ConversationFilter.Contacts.matches(actual))
        rows.dispose()
    }

    @Test fun skipUninitializedAndSip() {
        assertTrue(account("").personalRows(emptyList()).isEmpty())
        assertTrue(account(type = AccountConfig.ACCOUNT_TYPE_SIP).personalRows(emptyList()).isEmpty())
        assertEquals("b".repeat(40),account("b".repeat(40)).personalRows(emptyList()).single().uri.rawRingId)
    }

    @Test fun duplicateSelfThreadsChooseTheSameHistoryRegardlessOfLoadOrder() {
        val a = account()
        fun thread(key: String, started: String, history: String): Conversation {
            val chat = a.newSwarm(key, Conversation.Mode.OneToOne)
            chat.addContact(a.getContactFromCache(id), MemberRole.MEMBER)
            chat.updateTimestamps(mapOf("selfRootTime" to started, "selfHasHistory" to history))
            a.conversationStarted(chat)
            return chat
        }
        val empty = thread("a", "100", "0")
        val recent = thread("b", "300", "1")
        val saved = thread("z", "200", "1")
        val rows = listOf(empty, recent, saved)
        assertSame(saved, a.personalRows(rows).single())
        assertSame(saved, a.personalRows(rows.reversed(), "自己").single())
        assertSame(saved, a.selfConversation(id).blockingGet())
        assertEquals(3, a.getConversations().size)
        val tie = thread("c", "200", "1")
        assertSame(tie, a.personalRows(rows + tie).single())
        assertSame(tie, a.selfConversation(id).blockingGet())
    }

    @Test fun personalThreadsShareMessagesWithoutCrossingAccountsOrGroups() {
        val a = account()
        fun thread(key: String, owner: Account = a, group: Boolean = false): Conversation {
            val c = owner.newSwarm(key, if (group) Conversation.Mode.InvitesOnly else Conversation.Mode.OneToOne)
            c.addContact(owner.getContactFromCache(id), MemberRole.MEMBER)
            c.updateTimestamps(mapOf("selfRootTime" to "20", "selfHasHistory" to "1"))
            owner.conversationStarted(c)
            return c
        }
        fun note(c: Conversation, key: String, time: Long) {
            val m = net.jami.model.interaction.TextMessage(id, c.accountId, time, c, "same body", false)
            m.setSwarmInfo(c.uri.rawRingId, key, if (key == "z") "early" else null)
            c.addSwarmElement(m, true)
        }
        val b = thread("b")
        note(b, "middle", 50)
        val first = thread("a")
        note(first, "early", 30)
        note(first, "z", 50)
        note(b, "middle", 50)
        note(thread("group", group = true), "other", 80)
        note(thread("second", account()), "private", 90)
        for (c in listOf(first, b)) {
            assertEquals(listOf("early", "middle", "z"), c.sortedHistory.blockingGet().map { it.messageId })
            assertEquals("b", c.getMessage("middle")?.conversationId)
            assertEquals("z", c.lastEvent?.messageId)
            assertNull(c.getMessage("private"))
            assertNull(c.getMessage("other"))
        }
    }

    @Test fun personalThreadsShareLiveCallAndClearTogether() {
        val owner = account()
        fun thread(key: String): Conversation {
            val chat = owner.newSwarm(key, Conversation.Mode.OneToOne)
            chat.addContact(owner.getContactFromCache(id), MemberRole.MEMBER)
            chat.updateTimestamps(mapOf("selfRootTime" to "30", "selfHasHistory" to "1"))
            owner.conversationStarted(chat)
            return chat
        }
        val first = thread("a")
        val second = thread("b")
        val live = Conference(Call("local", "outbound", Uri.fromId(id), false, second.uri))
        val changes = first.calls.test()
        second.addConference(live)
        assertSame(live, first.currentCall)
        assertSame(live, first.getConference("outbound"))
        assertEquals(listOf(live), changes.values().last())
        first.removeConference(live)
        assertNull(second.currentCall)
        assertTrue(changes.values().last().isEmpty())
        assertEquals(listOf(live), changes.values()[1])
    }

    @Test fun chatAttachmentPlaybackStaysInApp() {
        val media = net.jami.model.interaction.DataTransfer.Companion
        for (name in listOf("audio_12.M4A", "录音.opus", "note.wav", "memo.amr", "a.ogg"))
            assertEquals("audio/*", media.playbackType(name, "application/octet-stream"))
        for (name in listOf("a.MOV", "clip.mp4", "video.webm", "a.mkv"))
            assertEquals("video/*", media.playbackType(name, null))
        assertEquals("audio/*", media.playbackType("no_extension", "audio/mpeg"))
        assertEquals("video/*", media.playbackType("no_extension", "video/mp4"))
        assertNull(media.playbackType("x.jpg", "image/jpeg"))
        assertNull(media.playbackType("a.mp4.pdf", "application/pdf"))
    }
}
