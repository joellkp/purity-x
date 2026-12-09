package lang.time;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import lang.executable.Executable;
import net.dv8tion.jda.api.events.Event;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.GenericSelectMenuInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.InteractionHook;

public class Session {

    public static Map<Long, Session> activeSessionMap = new ConcurrentHashMap<>();
    public static Map<Long, Session> activeAnswerMap = new ConcurrentHashMap<>();

    private Cooldown expireTime = new Cooldown(Cooldown.Type.SESSION);
    private State state = State.DEFAULT;
    private long userId;
    private Executable executable;
    private List<ResponseType> responseTypeList;
    private ResponseType receivedResponseType;
    private InteractionHook hook;
    private long interactionId;
    private long channelId;
    private Event originalEvent;
    private Event newEvent;

    public Session(
            Long userId, Event event, Executable executable, ResponseType responseType, ResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        activeSessionMap.remove(userId);
        activeSessionMap.put(userId, this);
    }

    public Session(
            Long userId,
            Event event,
            Executable executable,
            @Nullable Long interactionId,
            @Nullable Long channelId,
            ResponseType responseType,
            ResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.interactionId = interactionId == null ? 0L : interactionId;
        this.channelId = channelId == null ? 0L : channelId;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        activeSessionMap.remove(userId);
        activeSessionMap.put(userId, this);
    }

    public Session(
            Long userId,
            Event event,
            Executable executable,
            @Nullable Long interactionId,
            @Nullable Long channelId,
            boolean overwriteActiveSession,
            ResponseType responseType,
            ResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.interactionId = interactionId == null ? 0L : interactionId;
        this.channelId = channelId == null ? 0L : channelId;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        if (overwriteActiveSession) {
            activeSessionMap.remove(userId);
            activeSessionMap.put(userId, this);
        } else {
            activeAnswerMap.remove(userId);
            activeAnswerMap.put(userId, this);
        }
    }

    public void handle(Event newEvent, ResponseType type, boolean isSession) {
        this.newEvent = newEvent;
        this.receivedResponseType = type;
        if (checkIfSessionResponse() && process()) {
            if (isSession) {
                activeSessionMap.remove(userId);
            } else {
                activeAnswerMap.remove(userId);
            }
        }
    }

    public boolean checkIfSessionResponse() {
        if (responseTypeList.contains(receivedResponseType)) {
            switch (receivedResponseType) {
                case BUTTON -> {
                    ButtonInteractionEvent event = ((ButtonInteractionEvent) newEvent);
                    if (event.getMessage().getInteraction() != null) {
                        return event.getMessage().getInteraction().getIdLong() == interactionId;
                    } else {
                        return event.getMessage().getMessageReference().getMessageIdLong() == interactionId;
                    }
                }
                case MESSAGE -> {
                    return ((MessageReceivedEvent) newEvent).getChannel().getIdLong() == channelId;
                }
                case SELECTION -> {
                    return ((GenericSelectMenuInteractionEvent) newEvent)
                                    .getInteraction()
                                    .getMessage()
                                    .getInteraction()
                                    .getIdLong()
                            == interactionId;
                }
            }
        }
        return false;
    }

    public boolean process() {
        switch (state) {
            case DEFAULT -> {
                return executable.state_0();
            }
            case STATE_1 -> {
                return executable.state_1();
            }
            case STATE_2 -> {
                return executable.state_2();
            }
            case STATE_3 -> {
                return executable.state_3();
            }
            case STATE_4 -> {
                return executable.state_4();
            }
            case STATE_5 -> {
                return executable.state_5();
            }
        }
        return false;
    }

    public static synchronized void checkSessionExpireTime() {
        List<Map<Long, Session>> sessionMap = new ArrayList<>();
        {
            {
                sessionMap.add(activeSessionMap);
                sessionMap.add(activeAnswerMap);
            }
        }

        for (Map<Long, Session> map : sessionMap) {
            for (var entry : map.entrySet()) {
                if (entry.getValue().getExpireTime().isExpired()) {
                    map.remove(entry.getKey());
                }
            }
        }
    }

    public void update(
            State state,
            @Nullable Long interactionId,
            @Nullable Long channelId,
            ResponseType responseType,
            ResponseType... responseTypes) {
        this.state = state;
        this.interactionId = interactionId == null ? this.interactionId : interactionId;
        this.channelId = channelId == null ? this.channelId : channelId;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));
    }

    public void end() {
        activeSessionMap.remove(this.getUserId());
    }

    public Cooldown getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Cooldown expireTime) {
        this.expireTime = expireTime;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Executable getExecutable() {
        return executable;
    }

    public void setExecutable(Executable executable) {
        this.executable = executable;
    }

    public List<ResponseType> getResponseTypeList() {
        return responseTypeList;
    }

    public void setResponseTypeList(List<ResponseType> responseTypeList) {
        this.responseTypeList = responseTypeList;
    }

    public ResponseType getReceivedResponseType() {
        return receivedResponseType;
    }

    public void setReceivedResponseType(ResponseType receivedResponseType) {
        this.receivedResponseType = receivedResponseType;
    }

    public long getInteractionId() {
        return interactionId;
    }

    public void setInteractionId(long interactionId) {
        this.interactionId = interactionId;
    }

    public long getChannelId() {
        return channelId;
    }

    public void setChannelId(long channelId) {
        this.channelId = channelId;
    }

    public Event getOriginalEvent() {
        return originalEvent;
    }

    public void setOriginalEvent(Event originalEvent) {
        this.originalEvent = originalEvent;
    }

    public Event getNewEvent() {
        return newEvent;
    }

    public void setNewEvent(Event newEvent) {
        this.newEvent = newEvent;
    }

    public InteractionHook getHook() {
        return hook;
    }

    public void setHook(InteractionHook hook) {
        this.hook = hook;
    }

    public enum ResponseType {
        BUTTON(ButtonInteractionEvent.class),
        MESSAGE(MessageReceivedEvent.class),
        SELECTION(GenericSelectMenuInteractionEvent.class);

        private final Class eventClass;

        ResponseType(final Class eventClass) {
            this.eventClass = eventClass;
        }

        public Class getEventClass() {
            return eventClass;
        }
    }

    public enum State {
        DEFAULT,
        STATE_1,
        STATE_2,
        STATE_3,
        STATE_4,
        STATE_5,
    }
}
