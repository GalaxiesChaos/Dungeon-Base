package me.chaos.dun_base.Effects;

import me.chaos.dun_base.Events.Event;

public interface EffectTrigger<E extends Event> {
    void onTrigger();
}
