package lang.time;

import constants.Constants;
import io.messenger.EmbedFactory;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import lang.PurityBot;
import lang.Server;
import lang.User;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;

public class Poll {

    private long serverId;
    private long channelId;
    private String description = "";
    private int votes;
    private boolean active = true;
    private HashMap<Long, ArrayList<String>> participantsMap = new HashMap<>();
    private LinkedHashMap<Integer, Integer> voteCount = new LinkedHashMap<>();
    private LinkedHashMap<String, String> choices;
    private final Cooldown cooldown = new Cooldown(Cooldown.Type.POLL);
    private transient boolean update = false;

    public Poll(
            long serverId,
            long channelId,
            String description,
            int votes,
            LinkedHashMap<String, String> choices,
            @Nullable Duration duration,
            @Nullable OffsetDateTime date) {
        this.serverId = serverId;
        this.channelId = channelId;
        this.description = description;
        this.votes = votes;
        this.choices = choices;
        for (int i = 0; i < choices.size(); i++) {
            voteCount.put(i, 0);
        }
        if (duration != null) {
            cooldown.setExpireTime(OffsetDateTime.now());
            cooldown.extend(duration);
        } else if (date != null) {
            cooldown.setExpireTime(date);
        }
    }

    public synchronized String castVote(User user, String buttonId) {
        Integer vote = Integer.parseInt(buttonId.split(" ")[1]);
        String reply;
        if (participantsMap.containsKey(user.getUserId())) {
            ArrayList<String> voteList = participantsMap.get(user.getUserId());
            if (voteList.contains(vote.toString())) {
                voteCount.put(vote, voteCount.get(vote) - 1);
                voteList.remove(vote.toString());
                if (votes == 1) {
                    participantsMap.remove(user.getUserId());
                }
                reply = "Du hast erfolgreich deine Stimme zurückgezogen.";
            } else if (voteList.size() < votes) {
                voteCount.put(vote, voteCount.get(vote) + 1);
                voteList.add(vote.toString());
                reply = "Du hast erfolgreich für deine Auswahl abgestimmt.";
            } else if (votes == 1) {
                voteCount.put(Integer.parseInt(voteList.get(0)), voteCount.get(Integer.parseInt(voteList.get(0))) - 1);
                voteList.clear();
                voteCount.put(vote, voteCount.get(vote) + 1);
                voteList.add(vote.toString());
                reply = "Du hast erfolgreich deine Stimme geändert.";
            } else {
                reply =
                        "Du hast bereits deine Stimmen vergeben. Drücke eine deiner Wahlen erneut, um die Stimme zurückzuziehen.";
            }
        } else {
            ArrayList<String> list = new ArrayList<>();
            list.add(vote.toString());
            participantsMap.put(user.getUserId(), list);
            voteCount.put(vote, voteCount.get(vote) + 1);
            reply = "Du hast erfolgreich für deine Auswahl abgestimmt.";
        }
        String choices = !participantsMap.containsKey(user.getUserId())
                        || participantsMap.get(user.getUserId()).isEmpty()
                ? " - "
                : participantsMap.get(user.getUserId()).stream()
                        .map(x -> getChoices().keySet().stream().toList().get(Integer.parseInt(x)))
                        .collect(Collectors.joining(", "));
        reply = reply.concat("\nDeine aktuellen Stimmen sind: `%s`".formatted(choices));
        update = true;
        return reply;
    }

    private java.util.Set<Long> temporaryEmojiIds;

    public void setTemporaryEmojiIds(java.util.Set<Long> ids) {
        this.temporaryEmojiIds = new java.util.HashSet<>(ids);
    }

    public void deleteTempEmotes() {
        if (temporaryEmojiIds == null || temporaryEmojiIds.isEmpty() || Constants.TEMP_SERVER_ID == 0) return;
        Guild guild = PurityBot.jda.getGuildById(Constants.TEMP_SERVER_ID);
        if (guild == null) return;
        for (Long id : temporaryEmojiIds) {
            var copy = guild.getEmojiById(id);
            if (copy != null) copy.delete().queueAfter(5, TimeUnit.SECONDS);
        }
    }

    public void finish(Server server, Message message) {
        active = false;
        update = false;
        message.editMessageComponents(message.getComponents().get(0).asDisabled())
                .queue();
        message.editMessageEmbeds(EmbedFactory.pollEmbed(this)).queue();
        deleteTempEmotes();
        server.getPolls().remove(message.getIdLong());
    }

    public long getServerId() {
        return serverId;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public long getChannelId() {
        return channelId;
    }

    public void setChannelId(long channelId) {
        this.channelId = channelId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Map<Long, ArrayList<String>> getParticipantsMap() {
        return participantsMap;
    }

    public void setParticipantsMap(HashMap<Long, ArrayList<String>> participantsMap) {
        this.participantsMap = participantsMap;
    }

    public LinkedHashMap<String, String> getChoices() {
        return choices;
    }

    public void setChoices(LinkedHashMap<String, String> choices) {
        this.choices = choices;
    }

    public Cooldown getCooldown() {
        return cooldown;
    }

    public boolean isUpdate() {
        return update;
    }

    public void setUpdate(boolean update) {
        this.update = update;
    }

    public LinkedHashMap<Integer, Integer> getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(LinkedHashMap<Integer, Integer> voteCount) {
        this.voteCount = voteCount;
    }

    public int getVotes() {
        return votes;
    }

    public void setVotes(int votes) {
        this.votes = votes;
    }
}
