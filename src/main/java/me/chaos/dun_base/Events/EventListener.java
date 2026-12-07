package me.chaos.dun_base.Events;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface EventListener {
    void onEvent(CallbackInfo cbi);
}
