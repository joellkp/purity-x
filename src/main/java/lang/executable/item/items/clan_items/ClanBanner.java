package lang.executable.item.items.clan_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.net.URL;
import java.util.List;
import lang.Clan;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.emoji.CustomEmoji;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import util.EmbedUtil;

@ItemProperties(
        name = "Clan-Banner",
        alias = {"banner", "clanbanner", "cb"},
        emote = "🛡️",
        description = " ",
        usable = true,
        sellValue = 25000.0,
        shopPrice = 250000.0)
public class ClanBanner extends ClanItem {

    private transient String emoteOption;
    private transient Icon icon = null;

    public ClanBanner() {}

    public ClanBanner(int amount) {
        super(amount);
    }

    public ClanBanner(UseItemCommand command) {
        super(command);

        emoteOption = event.getOptionsByName("icon").isEmpty()
                ? null
                : event.getOption("icon").getAsString();
    }

    @Override
    public Item newInstance() {
        return new ClanBanner();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ClanBanner(command);
    }

    @Override
    public boolean isEligible() {
        if (clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && clanCommand.usedQuarterExpansion()
                && clanCommand.clanHasUserCount(5)
                && isValidEmote()) {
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
        String i = emoteOption;
        if (icon != null) {
            i = EmbedUtil.tempEmoteEmbed(Emoji.fromFormatted(emoteOption).asCustom(), "preview")
                    .getFormatted();
        }
        response = EmbedFactory.askResponse(
                command, Messages.CLAN_BANNER_QUESTION, i, clanCommand.getClan().getName());
        Messenger.respond(this, command.getEvent(), response, List.of(buttons), Session.ResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y") && isEligible()) {
            Clan clan = clanCommand.getClan();

            Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
            if (icon == null) {
                role.getManager().setIcon(emoteOption).queue();
            } else {
                role.getManager().setIcon(icon).queue();
            }
            response = EmbedFactory.successResponse(command, Messages.CLAN_BANNER_SUCCESS, clan.getName());
            user.removeItemFromInventory(new ClanBanner(), 1);

        } else {
            response = EmbedFactory.cancelResponse(command);
        }

        Messenger.edit(
                newEvent,
                response,
                List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        return true;
    }

    public boolean isValidEmote() {
        if (emoteOption == null) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON);
            return false;
        }

        try {
            EmojiUnion emoji = Emoji.fromFormatted(emoteOption);
            if (emoji.getType() == Emoji.Type.UNICODE) {
                emoteOption = emoji.getName();
                return true;
            } else if (!emoji.asCustom().isAnimated()
                    && !emoteOption.contains(" ")
                    && emoteOption.startsWith("<:")
                    && emoteOption.endsWith(">")
                    && emoteOption.split(":").length == 3) {
                icon = Icon.from(
                        new URL(CustomEmoji.ICON_URL.formatted(emoji.asCustom().getId(), "png")).openStream());
                return true;
            } else {
                if (emoji.asCustom().isAnimated()) {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON_NOT_ANIMATED);
                } else if (emoteOption.split(":").length > 3) {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON_MULTIPLE);
                } else {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON);
                }
                return false;
            }
        } catch (Exception ignored) {
            response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON);
        }
        return false;
    }
}
