package org.mini4k.duml

/**
 * The outer framing used by the RC-N1C in Android accessory ("DJI LogicLink") mode.
 *
 * Each USB read from the controller is one or more frames of the form:
 *
 *     55 CC 49 57 | len(uint16 LE) | 00 00 | <DUML packet of `len` bytes>
 *
 * confirmed on a real Mini 4K capture (2026-11-28): every read began with 55 CC 49 57,
 * the length field equalled the inner DUML packet length, and the two following bytes were 00 00.
 *
 * We reuse the same framing to send, so an outbound DUML packet reaches the controller the way
 * the official app's packets do.
 */
object LogicLink {
    val MAGIC = byteArrayOf(0x55, 0xCC.toByte(), 0x49, 0x57)
    const val HEADER_LENGTH = 8

    fun frame(duml: ByteArray): ByteArray {
        val out = ByteArray(HEADER_LENGTH + duml.size)
        MAGIC.copyInto(out, 0)
        out[4] = (duml.size and 0xFF).toByte()
        out[5] = (duml.size ushr 8).toByte()
        out[6] = 0
        out[7] = 0
        duml.copyInto(out, HEADER_LENGTH)
        return out
    }

    /** True if `data` at `offset` starts with the LogicLink magic. */
    fun hasMagic(data: ByteArray, offset: Int = 0): Boolean =
        offset + 4 <= data.size &&
            data[offset] == MAGIC[0] && data[offset + 1] == MAGIC[1] &&
            data[offset + 2] == MAGIC[2] && data[offset + 3] == MAGIC[3]
}
