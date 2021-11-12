package lang.executable.item.items.clan_items;

import constants.Constants;
import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.clans.Clan;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;
import util.UserUtil;

import java.util.stream.Collectors;

@ItemProperties(
        name = "option_256",
        alias = { "clanfoundation", "cgl", "clanfounder" },
        emote = "value_257",
        description = " ",
        sellValue = 4000.0,
        shopPrice = 5000.0
)
public class ClanFounder extends Item {

    public ClanFounder() {}

    public ClanFounder(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ClanFounder();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ClanFounder(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getLevel() >= Constants.REQUIRED_LEVEL_FOR_CLAN) {
            if(!user.getClans().stream().map(Clan::getOwnerId).collect(Collectors.toList()).contains(user.getUserId())) {
                if(user.getClans().size() <= 2) {
                    if(!event.getOptionsByName("text").isEmpty()) {
                        String name = event.getOptionsByName("text").get(0).getAsString();
                        event.replyEmbeds(EmbedFactory.embedClanFounderMessage(name, event.getUser(), UserUtil.getTotalXpAmount(user))).addActionRow(
                                        Button.success("Hinweis 258" + name, "Bestätigen"),
                                        Button.danger("Hinweis 259" + name, "Abbrechen"))
                                .queue((reply) -> {
                                    long interactionId = reply.getInteraction().getIdLong();
                                    session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                                    session.setState(SessionState.STATE_1);
                                });
                    } else {
                        event.replyEmbeds(EmbedFactory.embedClanFounderName(event.getUser(), UserUtil.getTotalXpAmount(user)))
                                .setContent(event.getUser().getAsMention())
                                .queue((reply) -> {
                                    session = new Session(user.getUserId(), event, this, null, event.getTextChannel().getIdLong(), SessionResponseType.MESSAGE);
                                });
                    }
                } else {
                    event.replyEmbeds(EmbedFactory.embedTooManyClans()).queue();
                }
            } else {
                event.replyEmbeds(EmbedFactory.embedAlreadyOwnClanError()).queue();
            }
        } else {
            event.replyEmbeds(EmbedFactory.embedRequiredLevelError(Constants.REQUIRED_LEVEL_FOR_CLAN)).queue();
        }
        return false;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {
        MessageReceivedEvent newEvent = (MessageReceivedEvent) session.getNewEvent();
        String name = newEvent.getMessage().getContentRaw();
        newEvent.getMessage().replyEmbeds(EmbedFactory.embedClanFounderMessage(name, newEvent.getAuthor(), UserUtil.getTotalXpAmount(user))).setActionRows(
                ActionRow.of(
                        Button.success("Hinweis 258" + name, "Bestätigen"),
                        Button.danger("Hinweis 259" + name, "Abbrechen")))
                .queue((reply) -> {
                    long interactionId = reply.getMessageReference().getMessageIdLong();
                    session.update(SessionState.STATE_1, interactionId, null, SessionResponseType.BUTTON);
                });
        return false;
    }

    @Override
    public boolean state_1() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();
        if(buttonId.startsWith("y _4")) {
            String name = buttonId.split(" _4 ")[1];
            Clan clan = new Clan(name, user.getUserId());
            server.getClanMap().put(name, clan);
            server.getClanIdMap().put(user.getUserId(), clan);
            user.getClans().add(clan);

            newEvent.editMessageEmbeds(EmbedFactory.embedClanFounderSuccess(name, newEvent.getUser(), UserUtil.getTotalXpAmount(user)))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("y", "Bestätigen").asDisabled(),
                                    Button.danger("n", "Abbrechen").asDisabled()))
                    .queue();

            user.removeItemFromInventory(new ClanFounder(), 1);
            return true;

        } else {

            String title = "Hinweis 92" + newEvent.getUser().getName();
            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(newEvent.getUser().getAvatarUrl(), title))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("y", "Bestätigen").asDisabled(),
                                    Button.danger("n", "Abbrechen").asDisabled()))
                    .queue();

            return true;
        }
    }
}
