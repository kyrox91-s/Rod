package me.rtx4090.multiRodTrigger.data;

import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;

import java.nio.ByteBuffer;
import java.util.UUID;

/** Stores HookInfo as 40 bytes in the rod's PersistentDataContainer. */
public final class HookInfoType implements PersistentDataType<byte[], HookInfo> {
    public static final HookInfoType INSTANCE = new HookInfoType();
    private static final int DATA_LENGTH = 40;

    private HookInfoType() {
    }

    @Override
    public Class<byte[]> getPrimitiveType() {
        return byte[].class;
    }

    @Override
    public Class<HookInfo> getComplexType() {
        return HookInfo.class;
    }

    @Override
    public byte[] toPrimitive(HookInfo info, PersistentDataAdapterContext context) {
        ByteBuffer buffer = ByteBuffer.allocate(DATA_LENGTH);
        putUuid(buffer, info.hookID());
        putUuid(buffer, info.worldID());
        buffer.putInt(info.chunkX());
        buffer.putInt(info.chunkZ());
        return buffer.array();
    }

    @Override
    public HookInfo fromPrimitive(byte[] bytes, PersistentDataAdapterContext context) {
        if (bytes.length != DATA_LENGTH) {
            throw new IllegalArgumentException("Invalid HookInfo data length: " + bytes.length);
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        UUID hookId = readUuid(buffer);
        UUID worldId = readUuid(buffer);
        return new HookInfo(hookId, worldId, buffer.getInt(), buffer.getInt());
    }

    private static void putUuid(ByteBuffer buffer, UUID uuid) {
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
    }

    private static UUID readUuid(ByteBuffer buffer) {
        return new UUID(buffer.getLong(), buffer.getLong());
    }
}
