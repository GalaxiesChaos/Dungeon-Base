package me.chaos.dun_base.mixin;

import me.chaos.dun_base.Events.EventTypes.PlayerTickEvent;
import me.chaos.dun_base.Events.ModEvents;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class PlayerTickMixin {
    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void dungeonBase$onTick(CallbackInfo ci) {
        if (!ModEvents.PLAYER_TICK.hasListeners()) return;
        PlayerTickEvent event = ModEvents.PLAYER_TICK.post(new PlayerTickEvent((ServerPlayer) (Object) this));
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
