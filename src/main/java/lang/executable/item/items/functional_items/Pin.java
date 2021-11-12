package lang.executable.item.items.functional_items;

import constants.Constants;
import io.messenger.EmbedFactory;
import lang.Server;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.entities.MessageReaction;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionRemoveEvent;

@ItemProperties(
        name = "Pin",
        alias = { "stecknadel", "pinD" },
        emote = "<:icon_400126:400126>",
        description = " ",
        sellValue = 20.0,
        shopPrice = 75.0
)
public class Pin extends Item {

    public Pin() {}

    public Pin(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new Pin();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new Pin(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        return false;
    }

    @Override
    public void reply() {}

    public void handleAddReaction(MessageReactionAddEvent event) {
        if(user.getItemAmount(new Pin()) >= 1) {
            user.removeItemFromInventory(new Pin(), 1);
            checkForEnoughReactions(event);

        } else {
            event.getReaction().removeReaction(event.getUser()).queue();
        }
    }

    public void handleRemoveReaction(MessageReactionRemoveEvent event) {
        user.addItemToInventory(new Pin(), 1);
    }

    public void checkForEnoughReactions(MessageReactionAddEvent event) {

        event.retrieveMessage().queue((message) -> {
            for(MessageReaction mr : message.getReactions()) {
                if(mr.getReactionEmote().getName().equals(Constants.DEFAULT_PIN_EMOTE_NAME) && mr.getCount() >= 2) {
                    repostHighlightInChannel(event, false);
                    break;
                }
            }
        });
    }

    public static void repostHighlightInChannel(MessageReactionAddEvent event, boolean isGold) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        long highlightChannelId = server.getHighlightChannelId();
        event.retrieveMessage().queue((message) -> {
            message.addReaction(Constants.LOCK_EMOTE_NAME).queue();
            event.getGuild().getTextChannelById(highlightChannelId).sendMessageEmbeds(EmbedFactory.highlightRepost(message, isGold)).queue();
        });

    }
}
