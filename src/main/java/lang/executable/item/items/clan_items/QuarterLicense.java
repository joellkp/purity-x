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

import java.util.EnumSet;

@ItemProperties(
        name = "option_260",
        alias = { "quarterlicense", "quli" },
        emote = "value_257",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 10000.0
)
public class QuarterLicense extends ClanItem {

    public QuarterLicense() {}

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
        Messenger.respond(this, event, EmbedFactory.askResponse(command, Messages.QUARTERLICENSE_QUESTION, clanCommand.getClan().getName()), ActionRowFactory.acceptButtons("Benutzen", null), SessionResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            Clan clan = clanCommand.getClan();
            Category clanCategory = newEvent.getGuild().getCategoryById(server.getClanCategoryId());

            TextChannel channel = newEvent.getGuild().createTextChannel(clan.getName() + "-clanchannel", clanCategory)
                            .addPermissionOverride(newEvent.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                            .addRolePermissionOverride(clan.getRoleId(), EnumSet.of(Permission.VIEW_CHANNEL), null)
                            .addMemberPermissionOverride(clan.getOwnerId(), EnumSet.of(Permission.MANAGE_CHANNEL), null)
                            .complete();
            clan.setTextMessageChannelId(channel.getIdLong());
            clan.setUserLimit(10);

            response = EmbedFactory.successResponse(command, Messages.QUARTERLICENSE_SUCCESS, clan.getName(), channel.getAsMention());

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
