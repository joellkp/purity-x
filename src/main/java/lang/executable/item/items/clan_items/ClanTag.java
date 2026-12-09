package lang.executable.item.items.clan_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.Clan;
import lang.Server;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;

@ItemProperties(
        name = "Clan-Tag",
        alias = {"clantag", "tag", "ct"},
        emote = "🛡️",
        description = " ",
        usable = true,
        sellValue = 1000.0,
        shopPrice = 5000.0)
public class ClanTag extends ClanItem {

    private transient String tag = "[Nicht gesetzt]";
    ;

    public ClanTag() {}

    public ClanTag(int amount) {
        super(amount);
    }

    public ClanTag(UseItemCommand command) {
        super(command);
        if (!event.getOptionsByName("name").isEmpty()) {
            tag = event.getOptionsByName("name").get(0).getAsString();
        }
    }

    @Override
    public Item newInstance() {
        return new ClanTag();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ClanTag(command);
    }

    @Override
    public boolean isEligible() {
        if (clanCommand.userOwnsClan(user.getUserId()) && tagIsValid()) {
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
        ActionRow buttons = ActionRowFactory.acceptButtons("Setzen", "Abbrechen");

        if (!event.getOptionsByName("name").isEmpty()) {
            response = EmbedFactory.askResponse(
                    command,
                    Messages.CLAN_TAG_QUESTION,
                    tag,
                    clanCommand.getClan().getName());
            Messenger.respond(
                            this, command.getEvent(), List.of(response), List.of(buttons), Session.ResponseType.BUTTON)
                    .setState(Session.State.STATE_1);
        } else {
            response = EmbedFactory.askResponse(
                    command,
                    Messages.CLAN_TAG_NAME_QUESTION,
                    clanCommand.getClan().getName());
            Messenger.respond(this, command.getEvent(), List.of(response));
        }
        return false;
    }

    @Override
    public boolean state_0() {
        MessageReceivedEvent newEvent = (MessageReceivedEvent) session.getNewEvent();
        tag = newEvent.getMessage().getContentRaw();

        if (tagIsValid()) {
            ActionRow buttons = ActionRowFactory.acceptButtons("Setzen", "Abbrechen");
            response = EmbedFactory.askResponse(
                    command,
                    Messages.CLAN_TAG_QUESTION,
                    tag,
                    clanCommand.getClan().getName());

            Messenger.edit(
                    this, Session.State.STATE_1, List.of(response), List.of(buttons), Session.ResponseType.BUTTON);
        }
        return false;
    }

    @Override
    public boolean state_1() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y") && isEligible()) {
            Clan clan = clanCommand.getClan();

            if (clan.getTag() == null) {
                Role role = event.getGuild()
                        .createRole()
                        .setName("〔 " + tag + " 〕")
                        .setMentionable(false)
                        .setHoisted(false)
                        .complete();
                clan.setRoleId(role.getIdLong());
                for (Long id : clan.getClanMemberMap().keySet()) {
                    event.getGuild()
                            .addRoleToMember(UserSnowflake.fromId(id), role)
                            .complete();
                }
                event.getGuild()
                        .modifyRolePositions()
                        .selectPosition(role)
                        .moveAbove(event.getGuild().getRoleById(server.getId(Server.IdKeys.BOOSTER_ROLE)))
                        .complete();

            } else {
                server.getClanTagMap().remove(clan.getTag());
                Role role = event.getGuild().getRoleById(clan.getRoleId());
                role.getManager().setName("〔 " + tag + " 〕").complete();
            }
            clan.setTag(tag);
            server.getClanTagMap().put(tag, clan);
            response = EmbedFactory.successResponse(command, Messages.CLAN_TAG_SUCCESS, clan.getName(), tag);

            user.removeItemFromInventory(new ClanTag(), 1);

        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        return true;
    }

    public boolean tagIsValid() {
        if (event.getOptionsByName("name").isEmpty() && tag.equals("[Nicht gesetzt]")) {
            return true;
        }

        if (server.getClans().containsKey(tag) || server.getClanTagMap().containsKey(tag)) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.CLAN_TAG_NOT_AVAILABLE, tag);
            return false;
        } else if (tag.length() > 5 || tag.length() < 2 || !tag.matches("[a-zA-Z0-9äöüÄÖÜ.-]*")) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.CLAN_TAG_WRONG_FORMAT);
            return false;
        } else {
            return true;
        }
    }
}
