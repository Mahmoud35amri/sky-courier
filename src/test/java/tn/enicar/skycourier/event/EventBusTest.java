package tn.enicar.skycourier.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {

    private static final GameEvent JUMP = GameEvent.at(GameEvent.Type.PLAYER_JUMPED, 10, 20);

    @Test
    void everyObserverIsNotifiedInSubscriptionOrder() {
        EventBus bus = new EventBus();
        List<String> calls = new ArrayList<>();
        bus.subscribe(e -> calls.add("son " + e.type()));
        bus.subscribe(e -> calls.add("effets " + e.type()));

        bus.publish(JUMP);

        assertEquals(List.of("son PLAYER_JUMPED", "effets PLAYER_JUMPED"), calls);
    }

    @Test
    void aFailingObserverDoesNotStopTheOthers() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(e -> {
            throw new IllegalStateException("carte son en panne");
        });
        bus.subscribe(received::add);

        bus.publish(JUMP);

        assertEquals(List.of(JUMP), received);
    }

    @Test
    void unsubscribedObserversHearNothing() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;
        bus.subscribe(listener);
        bus.unsubscribe(listener);

        bus.publish(JUMP);

        assertEquals(0, received.size());
        assertEquals(0, bus.listenerCount());
    }
}
