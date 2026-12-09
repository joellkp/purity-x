package lang.executable.item.items.functional_items;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.entities.MessageReaction;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;

@ItemProperties(
        name = "Pin",
        alias = {"stecknadel", "pind", "pin"},
        emote = "📌",
        description = " ",
        sellValue = 20.0,
        shopPrice = 75.0)
public class Pin extends Item {

    public Pin() {}

    public Pin(int amount) {
        super(amount);
    }

    public Pin(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Pin();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Pin(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Messenger.respond(
                event,
                EmbedFactory.errorResponse(
                        command,
                        Messages.Errors.ITEM_NOT_USABLE,
                        Item.emoji(this.getClass()),
                        this.getClass().getAnnotation(ItemProperties.class).name()),
                true);
        return false;
    }

    public void handleAddReaction(MessageReactionAddEvent event, User user) {
        if (user.getItemAmount(new Pin()) >= 1) {
            user.removeItemFromInventory(new Pin(), 1);
            checkForEnoughReactions(event);
        } else {
            user.setRemovePin(true);
            event.getReaction().removeReaction(event.getUser()).queue();
        }
    }

    public void handleRemoveReaction(User user) {
        user.addItemToInventory(new Pin(), 1);
    }

    public void checkForEnoughReactions(MessageReactionAddEvent event) {
        event.retrieveMessage().queue((message) -> {
            for (MessageReaction mr : message.getReactions()) {
                if (mr.getEmoji().getFormatted().equals(Constants.LOCK_EMOTE_NAME)) {
                    return;
                }
                if (mr.getEmoji().getFormatted().equals(Constants.DEFAULT_PIN_EMOTE_NAME) && mr.getCount() >= 3) {
                    repostHighlightInChannel(event, false);
                    break;
                }
            }
        });
    }

    public static void repostHighlightInChannel(MessageReactionAddEvent event, boolean isGold) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        event.retrieveMessage().queue((message) -> {
            message.addReaction(Emoji.fromFormatted(Constants.LOCK_EMOTE_NAME)).queue();
            event.getGuild()
                    .getTextChannelById(server.getId(Server.IdKeys.HIGHLIGHT_CHANNEL))
                    .sendMessageEmbeds(EmbedFactory.highlight(message, isGold))
                    .queue();
        });
    }
}
