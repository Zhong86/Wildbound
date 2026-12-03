package game.v2.overworld;

import java.util.HashMap;
import java.util.Map;

import game.battle.Wildling;

public class Inventory {

    private final int POTION_HEAL = 50;
    private final double ANTIDOTE_HEAL = 0.5;
    private static final Map<String, Integer> items = new HashMap<>();
    
    public static void add(String key, int val) {
        items.merge(key, val, Integer::sum);
    }

    public String use(String item, Wildling wildling) {
        if (items.getOrDefault(item, 0) <= 0) return "You don't have any " + item + "!";
        String name = wildling.getName();
        int currHP = wildling.getCurrentHP();
        switch (item) {
            case "potion" -> {
                if(wildling.isFainted() || currHP == wildling.getMaxHP()) return "Cannot use this item on " + name + "!";
                wildling.heal(POTION_HEAL);
                remove(item);
                return name + " recovered " + (wildling.getCurrentHP() - currHP) + " HP!";
            }
            case "antidote" -> {
                if(!wildling.isFainted()) return "Cannot use this item on " + name + "!";
                int heal = (int) (wildling.getMaxHP() * ANTIDOTE_HEAL);
                wildling.heal(heal);
                remove(item);
                return name + " recovered " + heal + " HP!"; 
            }

            default -> {
                return "Cannot use this item!";
            }
        }
    }

    public void remove(String key) {
        if(!items.containsKey(key)) return; 
        int newVal = Math.max(0, items.get(key)-1);
        items.put(key, newVal);
    }

    public String summary() {
        StringBuilder sb = new StringBuilder();
        boolean first = true; 
        for (Map.Entry<String, Integer> item : items.entrySet()) {
            if(!first) sb.append(", ");
            sb.append(item.getKey() + " " + item.getValue()); 
            first = false;
        }
        return sb.toString();
    }


    public static Map<String, Integer> getItems() {
        return items;
    }
}
