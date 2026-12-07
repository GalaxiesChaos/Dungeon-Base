package me.chaos.dun_base.Effects;

import me.chaos.dun_base.Events.Event;
import me.chaos.dun_base.Events.EventHolder;
import me.chaos.dun_base.Identfier;

import java.util.function.Predicate;

public abstract class Effects<E extends Event> {
    protected final Identfier ID;
    protected final EventHolder<E> trigger;
    protected final Predicate<E> condition;
    protected final EffectTrigger<E> action;
    protected EventHolder.Subscription<E> subscription;


    public Effects(String CID, EffectTrigger<E> Action, Predicate<E> con, EventHolder<E> Eventtrigger){
        this.trigger = Eventtrigger;
        this.ID = new Identfier("Effect", CID);
        this.action = Action;
        this.condition = con;
    }

    public void activate(){
        if(subscription != null) return;
        subscription = trigger.register(e ->{
            if(condition.test(e)){
                    action.onTrigger();
            }
        });
    }

    public void deactivate(){
        if (subscription != null)
            trigger.unregister(subscription);
        subscription = null;
    }


}
