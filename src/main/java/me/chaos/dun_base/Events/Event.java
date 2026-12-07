package me.chaos.dun_base.Events;

import me.chaos.dun_base.Identfier;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Event {
    Identfier ID = null;
    EventData data = null;
    boolean cancelable = false;

    abstract void trigger();
    abstract EventData getData();
    abstract void setCanceled(boolean cancel);
}
