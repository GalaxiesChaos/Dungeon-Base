package me.chaos.dun_base.mixin;

import me.chaos.dun_base.Events.EventListener;
import me.chaos.dun_base.Events.EventListeners.PlayerTickListener;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class PlayerTickMixin implements EventListener {
    @Inject(at = @At("HEAD"), method = "tick")
    public void onEvent(CallbackInfo ci) {
        PlayerTickListener.trigger(ci);
    }



}
