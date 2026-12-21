package com.ctomall.waweb.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactRulesTest {
    @Test
    fun phoneLookupParsesRegisteredAndUnregisteredNumbers() {
        val raw = """[
            {"query":"8613800000000","jid":"8613800000000@s.whatsapp.net","lid":"12345@lid","isIn":true,"businessName":""},
            {"query":"15550001111","jid":"15550001111@s.whatsapp.net","lid":"","isIn":false,"businessName":"Shop"}
        ]"""
        val results = parsePhoneLookupJson(raw)
        assertEquals(2, results.size)
        assertTrue(results[0].isIn)
        assertEquals("8613800000000@s.whatsapp.net", results[0].jid)
        assertNull(results[0].businessName)
        assertFalse(results[1].isIn)
        assertEquals("Shop", results[1].businessName)
    }

    @Test
    fun groupInfoParsesSubjectAndParticipants() {
        val raw = """{"jid":"1203@g.us","subject":"Ctomall QA","description":"test group",
            "participantCount":2,"participants":[
              {"jid":"111@s.whatsapp.net","phoneJid":"111@s.whatsapp.net","isAdmin":true,"isSuperAdmin":false},
              {"jid":"222@lid","phoneJid":"","isAdmin":false,"isSuperAdmin":false}
            ]}"""
        val g = parseGroupInfoJson(raw)
        assertEquals("Ctomall QA", g?.subject)
        assertEquals("test group", g?.description)
        assertEquals(2, g?.participantCount)
        assertTrue(g?.participants?.first()?.isAdmin == true)
        assertNull(g?.participants?.last()?.phoneJid)
    }

    @Test
    fun malformedInputsFailSoft() {
        assertTrue(parsePhoneLookupJson("not-json").isEmpty())
        assertTrue(parsePhoneLookupJson("[]").isEmpty())
        assertNull(parseGroupInfoJson("not-json"))
        assertNull(parseGroupInfoJson("{}"))
    }

    @Test
    fun participantNamesMapUsesDisplayNameAndSkipsBlanks() {
        val raw = """{"111@s.whatsapp.net":{"name":"Alice","savedName":"Alice Saved","pushName":"ali","altJid":"","phone":"111","avatarPath":"","isSelf":false},
            "222@lid":{"name":"","savedName":"","pushName":"Bob Push","altJid":"","phone":"","avatarPath":"","isSelf":false},
            "333@lid":{"name":"","savedName":"","pushName":"","altJid":"","phone":"","avatarPath":"","isSelf":false}}"""
        val names = parseParticipantNamesJson(raw)
        assertEquals("Alice", names["111@s.whatsapp.net"])
        assertEquals("Bob Push", names["222@lid"])
        assertFalse(names.containsKey("333@lid"))
        assertTrue(parseParticipantNamesJson("not-json").isEmpty())
    }
}
