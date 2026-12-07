package me.chaos.dun_base.Effects;

import me.chaos.dun_base.Events.Event;
import me.chaos.dun_base.Events.EventDataFolder.PlayerEventData;
import me.chaos.dun_base.Events.EventHolder;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public abstract class PlayerEffects<E extends Event> extends Effects<E>{
    private Set<UUID> Unlocked = new HashSet<>();
    private PlayerEventData data;

    public PlayerEffects(String CID, EffectTrigger<E> Action, Predicate<E> con, EventHolder<E> Eventtrigger) {
        super(CID, Action, con, Eventtrigger);
    }

    public void add(ServerPlayer player){
        Unlocked.add(player.getUUID());
    }

    public void remove(ServerPlayer player){
        Unlocked.remove(player.getUUID());
    }

    @Override
    public void activate(){
        if (subscription != null) return;
        subscription = trigger.register(e -> {
           if(condition.test(e)){
               data = (PlayerEventData) e.getData();
               if(Unlocked.contains(data.getPlayer().getUUID())) {
                   action.onTrigger();
               }
           }
        });
    }
}
