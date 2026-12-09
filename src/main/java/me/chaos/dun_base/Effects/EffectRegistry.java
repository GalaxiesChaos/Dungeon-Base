package me.chaos.dun_base.Effects;

import java.util.ArrayList;
import java.util.List;

public class EffectRegistry {
    private List<Effects> Registry = new ArrayList<>();

    public void Register(Effects effect){
        Registry.add(effect);
    }

    public void init(){
        for (Effects e : Registry){
          e.activate();
        }
    }


}
