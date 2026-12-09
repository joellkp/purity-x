package lang.executable.item.items.clan_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import java.util.List;
import lang.Clan;
import lang.Server;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;

@ItemProperties(
        name = "Quartierlizenz",
        alias = {"quarterlicense", "quli"},
        emote = "🏠",
        description = " ",
        usable = true,
        sellValue = 5000.0,
        shopPrice = 50000.0)
public class QuarterLicense extends ClanItem {

    public QuarterLicense() {}

    public QuarterLicense(int amount) {
        super(amount);
    }

    public QuarterLicense(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new QuarterLicense();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new QuarterLicense(command);
    }

    @Override
    public boolean isEligible() {
        if (clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && clanTagSet()
                && notAlreadyUsed()) {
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
        Messenger.respond(
                this,
                event,
                EmbedFactory.askResponse(
                        command,
                        Messages.QUARTERLICENSE_QUESTION,
                        Item.emoji(QuarterLicense.class),
                        clanCommand.getClan().getName()),
                List.of(ActionRowFactory.acceptButtons("Benutzen", null)),
                Session.ResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y")) {
            Clan clan = clanCommand.getClan();
            Category clanCategory = newEvent.getGuild().getCategoryById(server.getId(Server.IdKeys.CLAN_CATEGORY));

            ChannelAction<TextChannel> action = newEvent.getGuild()
                    .createTextChannel(clan.getName() + "-clanchannel", clanCategory)
                    .addPermissionOverride(
                            newEvent.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                    .addRolePermissionOverride(
                            clan.getRoleId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null)
                    .addMemberPermissionOverride(clan.getOwnerId(), EnumSet.of(Permission.MANAGE_CHANNEL), null);

            for (long id : clan.getClanMemberMap().keySet()) {
                action = action.addMemberPermissionOverride(
                        id, EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null);
            }

            TextChannel channel = action.complete();
            server.getIds(Server.IdKeys.BOT_CHANNEL).add(channel.getIdLong());
            clan.setTextMessageChannelId(channel.getIdLong());
            clan.setUserLimit(10);

            response = EmbedFactory.successResponse(
                    command,
                    Messages.QUARTERLICENSE_SUCCESS,
                    Item.emoji(QuarterLicense.class),
                    clan.getName(),
                    channel.getAsMention());
            Messenger.postEvent(
                    false,
                    null,
                    server,
                    EmbedFactory.event(
                            "Clanquartier Erstellung",
                            null,
                            Item.imageUrl(QuarterLicense.class),
                            Messages.Events.CLANQUARTERCREATION,
                            clanCommand.getClan().getName(),
                            Item.emoji(QuarterLicense.class),
                            newEvent.getMessage().getJumpUrl()));

            user.removeItemFromInventory(new QuarterLicense(), 1);
        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(newEvent.getMessage().getActionRows().get(0)));
        return true;
    }

    public boolean notAlreadyUsed() {
        if (clanCommand.getClan().getUserLimit() == 5) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                command,
                Messages.Errors.QUARTERLICENSE_ALREADY_USED,
                clanCommand.getClan().getName());
        return false;
    }

    public boolean clanTagSet() {
        if (clanCommand.getClan().getTag() != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                command,
                Messages.Errors.QUARTERLICENSE_CLAN_TAG_NOT_SET,
                clanCommand.getClan().getName());
        return false;
    }
}
