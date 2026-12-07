package me.chaos.dun_base.Events.EventListeners;

import me.chaos.dun_base.Events.Event;
import me.chaos.dun_base.Events.EventData;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class PlayerTickListener implements Event {

    public static void trigger(CallbackInfo info) {
        trigger();
    }

    @Override
    public void trigger() {

    }

    @Override
    public EventData getData() {
        return null;
    }

    @Override
    public void setCanceled(boolean cancel) {

    }
}
