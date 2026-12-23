package de.maxhenkel.voicechat.plugins;

import de.maxhenkel.voicechat.api.events.Event;
import net.minecraft.util.Pair;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class EventBuilder {

    private final Map<Class<? extends Event>, List<Pair<Integer, Consumer<? extends Event>>>> events;

    private EventBuilder() {
        events = new HashMap<>();
    }

    public <T extends Event> EventBuilder addEvent(Class<T> eventClass, Consumer<T> event, int priority) {
        List<Pair<Integer, Consumer<? extends Event>>> eventList = this.events.getOrDefault(eventClass, new ArrayList<>());
        eventList.add(new Pair<>(priority, event));
        this.events.put(eventClass, eventList);
        return this;
    }

    public Map<Class<? extends Event>, List<Consumer<? extends Event>>> build() {
        Map<Class<? extends Event>, List<Consumer<? extends Event>>> result = new HashMap<>();
        for (Map.Entry<Class<? extends Event>, List<Pair<Integer, Consumer<? extends Event>>>> entry : events.entrySet()) {
            result.put(entry.getKey(), entry.getValue().stream().sorted((o1, o2) -> Integer.compare(o2.getLeft(), o1.getLeft())).map(Pair::getRight).collect(Collectors.toList()));
        }
        return result;
    }

    public static EventBuilder create() {
        return new EventBuilder();
    }

}
