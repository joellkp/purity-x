package lang.executable.sessions;

import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public enum SessionResponseType {

    BUTTON(ButtonClickEvent.class),
    MESSAGE(MessageReceivedEvent.class),
    SELECTION(SelectionMenuEvent.class);

    private final Class eventClass;

    SessionResponseType(final Class eventClass) {
        this.eventClass = eventClass;
    }

    public Class getEventClass() {
        return eventClass;
    }
}
