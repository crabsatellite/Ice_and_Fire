package com.github.alexthe666.iceandfire.message;

/**
 * This class is no longer needed in NeoForge 1.21.1.
 * Packet handling is now done via static handle() methods on each CustomPacketPayload record.
 * Kept as an empty class to prevent compilation errors from any remaining references.
 */
public class MessageHandler {
    private MessageHandler() {
        // No-op: packet handling is now done directly in each message record
    }
}
