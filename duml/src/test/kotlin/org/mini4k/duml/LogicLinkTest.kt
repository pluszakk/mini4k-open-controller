package org.mini4k.duml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class LogicLinkTest {
    @Test
    fun framesWithMagicAndLength() {
        val duml = DumlPacket.build(2, 0, 3, 0, 1, false, 1, 0, 0x00, 0x01).raw
        val frame = LogicLink.frame(duml)
        // 55 CC 49 57 | len LE | 00 00 | duml
        assertEquals("55 cc 49 57", frame.toHex(0, 4))
        assertEquals(duml.size, (frame[4].toInt() and 0xFF) or ((frame[5].toInt() and 0xFF) shl 8))
        assertEquals(0, frame[6].toInt())
        assertEquals(0, frame[7].toInt())
        assertEquals(duml.toHex(), frame.toHex(LogicLink.HEADER_LENGTH, duml.size))
    }

    @Test
    fun matchesWrapperObservedOnHardware() {
        // Real inbound frame began "55 cc 49 57 0e 00 00 00" before a 14-byte DUML packet.
        // A 14-byte packet is the 13-byte minimum plus a single payload byte.
        val duml = DumlPacket.build(14, 0, 2, 0, 0, true, 0, 0, 0x09, 0x36, hexToBytes("00")).raw
        assertEquals(14, duml.size)
        val frame = LogicLink.frame(duml)
        assertEquals("55 cc 49 57 0e 00 00 00", frame.toHex(0, 8))
        assertTrue(LogicLink.hasMagic(frame))
    }

    @Test
    fun onlyAllowlistedCommandsCanBeBuilt() {
        // Allowed: get version.
        val ok = SafeQueries.buildAllowed(3, SafeQueries.SET_GENERAL, SafeQueries.ID_GET_VERSION, 1)
        assertEquals(0x00, ok.cmdSet)
        assertEquals(0x01, ok.cmdId)
        assertEquals(2, ok.senderType) // MobileApp

        // Refused: anything else, e.g. a flight-control set.
        assertFailsWith<IllegalArgumentException> {
            SafeQueries.buildAllowed(3, 0x03, 0x01, 1)
        }
        assertFailsWith<IllegalArgumentException> {
            SafeQueries.buildAllowed(3, 0x06, 0x05, 1) // the RC control-channel command
        }
    }

    @Test
    fun versionQueryFrameIsWellFormed() {
        val frame = SafeQueries.versionQueryFrame(3, 0xFF00)
        assertTrue(LogicLink.hasMagic(frame))
        val inner = frame.copyOfRange(LogicLink.HEADER_LENGTH, frame.size)
        val p = DumlPacket(inner)
        assertEquals(0x00, p.cmdSet)
        assertEquals(0x01, p.cmdId)
        assertEquals(3, p.receiverType)
        assertTrue(SafeQueries.isAllowed(p.cmdSet, p.cmdId))
    }
}
