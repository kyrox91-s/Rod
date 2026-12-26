package fr.kyzry.fishingrod.data;

import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;

import java.nio.ByteBuffer;
import java.util.UUID;

/** Stores HookInfo as 40 bytes in the fishing rod's PersistentDataContainer. */
public final class HookInfoType implements PersistentDataType<byte[], HookInfo> {
    public static final HookInfoType INSTANCE = new HookInfoType();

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
        ByteBuffer buffer = ByteBuffer.allocate(40);
        buffer.putLong(info.hookId().getMostSignificantBits());
        buffer.putLong(info.hookId().getLeastSignificantBits());
        buffer.putLong(info.worldId().getMostSignificantBits());
        buffer.putLong(info.worldId().getLeastSignificantBits());
        buffer.putInt(info.chunkX());
        buffer.putInt(info.chunkZ());
        return buffer.array();
    }

    @Override
    public HookInfo fromPrimitive(byte[] bytes, PersistentDataAdapterContext context) {
        if (bytes.length != 40) {
            throw new IllegalArgumentException("Invalid HookInfo data length: " + bytes.length);
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        UUID hookId = new UUID(buffer.getLong(), buffer.getLong());
        UUID worldId = new UUID(buffer.getLong(), buffer.getLong());
        return new HookInfo(hookId, worldId, buffer.getInt(), buffer.getInt());
    }
}
