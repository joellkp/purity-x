package lang.executable.item.items.clan_items;

import io.messenger.*;
import lang.clans.Clan;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Category;
import net.dv8tion.jda.api.entities.TextChannel;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;

import java.util.EnumSet;

@ItemProperties(
        name = "Quartierlizenz",
        alias = { "quarterlicense", "quli" },
        emote = "<:icon_400190:400190>",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0,
        imageUrl = "https://example.invalid/resource/370"
)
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
        if(clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && clanTagSet()
                && notAlreadyUsed()) {
            return true;
        } else {
            if(clanCommand.getResponse() != null) {
                response = clanCommand.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {
        Messenger.respond(this, event, EmbedFactory.askResponse(command, Messages.QUARTERLICENSE_QUESTION, QuarterLicense.class.getAnnotation(ItemProperties.class).emote(), clanCommand.getClan().getName()), ActionRowFactory.acceptButtons("Benutzen", null), SessionResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            Clan clan = clanCommand.getClan();
            Category clanCategory = newEvent.getGuild().getCategoryById(server.getClanCategoryId());

            ChannelAction<TextChannel> action = newEvent.getGuild().createTextChannel(clan.getName() + "-clanchannel", clanCategory)
                    .addPermissionOverride(newEvent.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                    .addRolePermissionOverride(clan.getRoleId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE), null)
                    .addMemberPermissionOverride(clan.getOwnerId(), EnumSet.of(Permission.MANAGE_CHANNEL), null);

            for(long id : clan.getClanMemberMap().keySet()) {
                action = action.addMemberPermissionOverride(id, EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE), null);
            }

            TextChannel channel = action.complete();
            server.getBotChannelIds().add(channel.getIdLong());
            clan.setTextMessageChannelId(channel.getIdLong());
            clan.setUserLimit(10);

            response = EmbedFactory.successResponse(command, Messages.QUARTERLICENSE_SUCCESS, QuarterLicense.class.getAnnotation(ItemProperties.class).emote(), clan.getName(), channel.getAsMention());
            Messenger.postEvent(false, null, server, EmbedFactory.event("Clanquartier Erstellung", null, QuarterLicense.class.getAnnotation(ItemProperties.class).imageUrl(), EventMessages.CLANQUARTERCREATION, clanCommand.getClan().getName(), QuarterLicense.class.getAnnotation(ItemProperties.class).emote(), newEvent.getMessage().getJumpUrl()));

            user.removeItemFromInventory(new QuarterLicense(), 1);
        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        ActionRow buttons = ActionRowFactory.disableButtons(ActionRowFactory.acceptButtons("Benutzen", "Abbrechen"));
        Messenger.edit(newEvent, response, buttons);
        return true;
    }

    public boolean notAlreadyUsed() {
        if(clanCommand.getClan().getUserLimit() == 5) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, ErrorMessages.QUARTERLICENSE_ALREADY_USED, clanCommand.getClan().getName());
        return false;
    }

    public boolean clanTagSet() {
        if(clanCommand.getClan().getTag() != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(command, ErrorMessages.QUARTERLICENSE_CLAN_TAG_NOT_SET, clanCommand.getClan().getName());
        return false;
    }
}
