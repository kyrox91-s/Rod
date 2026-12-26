package me.rtx4090.multiRodTrigger.data;

import me.rtx4090.multiRodTrigger.MultiRodTrigger;
import org.bukkit.NamespacedKey;

public final class Key {
    public static final NamespacedKey BOUND_INFO = new NamespacedKey(
            MultiRodTrigger.getPlugin(), "bound_info"
    );

    private Key() {
    }
}
