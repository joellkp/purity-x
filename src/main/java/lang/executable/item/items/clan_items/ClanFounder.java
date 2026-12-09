package lang.executable.item.items.clan_items;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lang.Clan;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import util.UserUtil;

@ItemProperties(
        name = "Gründungslizenz",
        alias = {"clanfoundation", "cgl", "clanfounder"},
        emote = "🛡️",
        description = " ",
        usable = true,
        sellValue = 4000.0,
        shopPrice = 10000.0)
public class ClanFounder extends ClanItem {

    private transient String clanName = "[Nicht gesetzt]";
    private transient Clan newClan;

    public ClanFounder() {}

    public ClanFounder(int amount) {
        super(amount);
    }

    public ClanFounder(UseItemCommand command) {
        super(command);
        if (!event.getOptionsByName("name").isEmpty()) {
            clanName = event.getOptionsByName("name").get(0).getAsString();
        }
    }

    @Override
    public Item newInstance() {
        return new ClanFounder();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ClanFounder(command);
    }

    @Override
    public boolean isEligible() {
        if (clanCommand.userIsLevel(Constants.REQUIRED_LEVEL_FOR_CLAN)
                && userOwnsAlreadyClan()
                && isNotInMaxAmountClans()
                && nameIsValid()) {
            return true;
        } else {
            if (clanCommand.getResponse() != null) {
                response = clanCommand.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {
        newClan = new Clan(clanName, user.getUserId());
        newClan.setClanXpAmount(UserUtil.getTotalXpAmountBad(user));
        MessageEmbed preview = EmbedFactory.clanInfo(clanCommand, newClan);
        ActionRow buttons = ActionRowFactory.acceptButtons("Gründen", "Abbrechen");

        if (!event.getOptionsByName("name").isEmpty()) {
            response = EmbedFactory.askResponse(command, Messages.CLANFOUNDER_QUESTION, clanName);
            Messenger.respond(
                            this,
                            command.getEvent(),
                            List.of(response, preview),
                            List.of(buttons),
                            Session.ResponseType.BUTTON)
                    .setState(Session.State.STATE_1);
        } else {
            response = EmbedFactory.askResponse(command, Messages.CLANFOUNDER_NAME_QUESTION);
            Messenger.respond(this, command.getEvent(), List.of(response, preview));
        }
        return false;
    }

    @Override
    public boolean state_0() {
        MessageReceivedEvent newEvent = (MessageReceivedEvent) session.getNewEvent();
        clanName = newEvent.getMessage().getContentRaw();

        if (nameIsValid()) {
            newClan.setName(clanName);
            MessageEmbed preview = EmbedFactory.clanInfo(clanCommand, newClan);
            ActionRow buttons = ActionRowFactory.acceptButtons("Gründen", "Abbrechen");
            response = EmbedFactory.askResponse(command, Messages.CLANFOUNDER_QUESTION, clanName);

            Messenger.edit(
                    this,
                    Session.State.STATE_1,
                    List.of(response, preview),
                    List.of(buttons),
                    Session.ResponseType.BUTTON);
        }
        return false;
    }

    @Override
    public boolean state_1() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y") && isEligible()) {
            server.getClans().put(newClan.getName(), newClan);
            server.getClanIdMap().put(user.getUserId(), newClan);
            user.getClans().add(newClan);

            response = EmbedFactory.successResponse(
                    command, Messages.CLANFOUNDER_SUCCESS, newClan.getName(), Item.emoji(ClanTag.class));
            user.removeItemFromInventory(new ClanFounder(), 1);

            Messenger.postEvent(
                    false,
                    null,
                    server,
                    EmbedFactory.event(
                            "Clangründung",
                            null,
                            null,
                            Messages.Events.CLANCREATION,
                            newClan.getName(),
                            event.getUser().getAsMention(),
                            newEvent.getMessage().getJumpUrl()));
        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        return true;
    }

    public boolean userOwnsAlreadyClan() {
        if (!server.getClanIdMap().containsKey(user.getUserId())) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, Messages.Errors.CLAN_ALREADY_OWNED);
        return false;
    }

    public boolean isNotInMaxAmountClans() {
        if (user.getClans().size() < 3) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                command, Messages.Errors.CLAN_LIMIT_REACHED, event.getUser().getAsMention());
        return false;
    }

    public boolean nameIsValid() {
        if (event.getOptionsByName("name").isEmpty() && clanName.equals("[Nicht gesetzt]")) {
            return true;
        }

        if (server.getClans().keySet().stream()
                        .map(String::toLowerCase)
                        .collect(Collectors.toList())
                        .contains(clanName.toLowerCase(Locale.ROOT))
                || server.getClanTagMap().keySet().stream()
                        .map(String::toLowerCase)
                        .collect(Collectors.toList())
                        .contains(clanName.toLowerCase(Locale.ROOT))) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.CLAN_NAME_NOT_AVAILABLE, clanName);
            return false;
        } else if (clanName.equals("[Nicht gesetzt]")
                || clanName.length() > 15
                || clanName.length() < 3
                || !clanName.matches("([a-zA-Z0-9äöüÄÖÜ.-]*)(\\s*)")) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.CLAN_NAME_WRONG_FORMAT);
            return false;
        } else {
            return true;
        }
    }
}
