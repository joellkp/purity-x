package lang.executable.sessions;

import lang.executable.Executable;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.Event;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.InteractionHook;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Session {

    public static Map<Long, Session> activeSessionMap = new ConcurrentHashMap<>();
    public static Map<Long, Session> activeAnswerMap = new ConcurrentHashMap<>();
    private Cooldown expireTime = new Cooldown(CooldownType.SESSION);
    private SessionState state = SessionState.DEFAULT;
    private long userId;
    private Executable executable;
    private List<SessionResponseType> responseTypeList;
    private SessionResponseType receivedResponseType;
    private InteractionHook hook;
    private long interactionId;
    private long channelId;
    private Event originalEvent;
    private Event newEvent;

    public Session(Long userId, Event event, Executable executable, SessionResponseType responseType, SessionResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        activeSessionMap.remove(userId);
        activeSessionMap.put(userId, this);
    }

    public Session(Long userId, Event event, Executable executable, @Nullable Long interactionId, @Nullable Long channelId, SessionResponseType responseType, SessionResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.interactionId = interactionId == null? 0L : interactionId;
        this.channelId = channelId == null? 0L : channelId;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        activeSessionMap.remove(userId);
        activeSessionMap.put(userId, this);
    }

    public Session(Long userId, Event event, Executable executable, @Nullable Long interactionId, @Nullable Long channelId, boolean overwriteActiveSession, SessionResponseType responseType, SessionResponseType... responseTypes) {
        this.originalEvent = event;
        this.userId = userId;
        this.executable = executable;
        this.interactionId = interactionId == null? 0L : interactionId;
        this.channelId = channelId == null? 0L : channelId;
        this.responseTypeList = new ArrayList<>();
        this.responseTypeList.add(responseType);
        this.responseTypeList.addAll(Arrays.asList(responseTypes));

        if(overwriteActiveSession) {
            activeSessionMap.remove(userId);
            activeSessionMap.put(userId, this);
        } else {
            activeAnswerMap.remove(userId);
            activeAnswerMap.put(userId, this);
        }
    }

    public void handle(Event newEvent, SessionResponseType type, boolean isSession) {
        this.newEvent = newEvent;
        this.receivedResponseType = type;
        if(checkIfSessionResponse() && process()) {
            if(isSession) {
                activeSessionMap.remove(userId);
            } else {
                activeAnswerMap.remove(userId);
            }
        }
    }

    public boolean checkIfSessionResponse() {
        if(responseTypeList.contains(receivedResponseType)) {
            switch(receivedResponseType) {
                case BUTTON -> {
                    ButtonClickEvent event = ((ButtonClickEvent) newEvent);
                    if(event.getMessage().getInteraction() != null) {
                        return event.getMessage().getInteraction().getIdLong() == interactionId;
                    } else {
                        return event.getMessage().getMessageReference().getMessageIdLong() == interactionId;
                    }
                }
                case MESSAGE -> {
                    return ((MessageReceivedEvent) newEvent).getTextChannel().getIdLong() == channelId;
                }
                case SELECTION -> {
                    return ((SelectionMenuEvent) newEvent).getInteraction().getMessage().getInteraction().getIdLong() == interactionId;
                }
            }
        }
        return false;
    }

    public boolean process() {

        switch(state.toInt()) {
            case 0 -> {
                return executable.state_0();
            }
            case 1 -> {
                return executable.state_1();
            }
            case 2 -> {
                return executable.state_2();
            }
            case 3 -> {
                return executable.state_3();
            }
            case 4 -> {
                return executable.state_4();
            }
            case 5 -> {
                return executable.state_5();
            }
        }
        return false;
    }

    public static synchronized void checkSessionExpireTime() {
        List<Map<Long, Session>> sessionMap = new ArrayList<>(); {{
            sessionMap.add(activeSessionMap);
            sessionMap.add(activeAnswerMap);
        }}

        for(Map<Long, Session> map : sessionMap) {
            for(var entry : map.entrySet()) {
                if(entry.getValue().getExpireTime().expired()) {
                    map.remove(entry.getKey());
                }
            }
        }
    }

    public void update(SessionState state, @Nullable Long interactionId, @Nullable Long channelId, SessionResponseType responseType, SessionResponseType... responseTypes) {
        this.state = state;
        this.interactionId = interactionId == null? this.interactionId : interactionId;
        this.channelId = channelId == null? this.channelId : channelId;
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

    public SessionState getState() {
        return state;
    }

    public void setState(SessionState state) {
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

    public List<SessionResponseType> getResponseTypeList() {
        return responseTypeList;
    }

    public void setResponseTypeList(List<SessionResponseType> responseTypeList) {
        this.responseTypeList = responseTypeList;
    }

    public SessionResponseType getReceivedResponseType() {
        return receivedResponseType;
    }

    public void setReceivedResponseType(SessionResponseType receivedResponseType) {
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
}
