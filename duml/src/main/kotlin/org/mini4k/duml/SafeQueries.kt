package org.mini4k.duml

/**
 * The ONLY packets this project is allowed to transmit, for now.
 *
 * SAFETY POLICY: during protocol analysis we only ever send harmless *status queries* — never
 * a flight, motor, gimbal or camera command. This object is the single choke point for that
 * policy. [buildAllowed] refuses to build anything whose (cmdSet, cmdId) is not on [ALLOWLIST],
 * and the transport layer must route every outbound packet through it. Adding a command here is
 * a deliberate, reviewable act.
 *
 * All entries below are read-only inquiries confirmed as such by the public DJI DUML tooling
 * (o-gs/dji-firmware-tools, comm_serialtalk.py). None commands movement.
 */
object SafeQueries {
    /** General command set. */
    const val SET_GENERAL = 0x00

    /** General / get version: asks a component for its hardware and firmware version. Read only. */
    const val ID_GET_VERSION = 0x01

    /** (cmdSet, cmdId) pairs this project may transmit. Nothing else can be built or sent. */
    val ALLOWLIST: Set<Pair<Int, Int>> = setOf(
        SET_GENERAL to ID_GET_VERSION,
    )

    fun isAllowed(cmdSet: Int, cmdId: Int): Boolean = (cmdSet to cmdId) in ALLOWLIST

    /**
     * Builds a DUML packet only if its command is on the allowlist, otherwise throws.
     * Every outbound packet in the app is created through this function.
     */
    fun buildAllowed(
        receiverType: Int,
        cmdSet: Int,
        cmdId: Int,
        sequence: Int,
        payload: ByteArray = ByteArray(0),
    ): DumlPacket {
        require(isAllowed(cmdSet, cmdId)) {
            "Refusing to build a non-allowlisted command: set=0x%02x id=0x%02x".format(cmdSet, cmdId)
        }
        return DumlPacket.build(
            senderType = 2, // MobileApp
            senderIndex = 0,
            receiverType = receiverType,
            receiverIndex = 0,
            sequence = sequence,
            isResponse = false,
            ackType = 1, // ask for an acknowledgement so we can see the component answer
            encryptType = 0,
            cmdSet = cmdSet,
            cmdId = cmdId,
            payload = payload,
        )
    }

    /** A get-version query, already wrapped in a LogicLink frame, ready to write to the accessory. */
    fun versionQueryFrame(receiverType: Int, sequence: Int): ByteArray =
        LogicLink.frame(buildAllowed(receiverType, SET_GENERAL, ID_GET_VERSION, sequence).raw)
}
