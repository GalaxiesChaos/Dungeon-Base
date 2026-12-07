package me.chaos.dun_base.Events;

import me.chaos.dun_base.Identfier;

import java.util.HashMap;
import java.util.Map;

public class EventHandler {
    private Map<Identfier, Event> EventMap = new HashMap<>();

    public void register(Identfier ID, Event event){
        EventMap.put(ID,event);
    }

}
