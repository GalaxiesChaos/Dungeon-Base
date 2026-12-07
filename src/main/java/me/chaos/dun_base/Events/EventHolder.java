package me.chaos.dun_base.Events;

public class EventHolder<E extends Event> {
    Event event;
    public EventHolder(Event ev){
        this.event = ev;
    }

    public void onEvent(){

    }
}
