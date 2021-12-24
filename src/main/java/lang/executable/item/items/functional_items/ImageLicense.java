package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

@ItemProperties(
        name = "Bildlizenz",
        alias = { "option_263", "imagelicense" },
        emote = "<:icon_400192:400192>",
        description = " ",
        sellValue = 100.0,
        shopPrice = 500.0,
        imageUrl = "https://example.invalid/resource/372"
)
public class ImageLicense extends Item {

    public ImageLicense() {}

    public ImageLicense(int amount) {
        super(amount);
    }

    public ImageLicense(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ImageLicense();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ImageLicense(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.errorResponse(command, ErrorMessages.ITEM_NOT_USABLE, this.getClass().getAnnotation(ItemProperties.class).emote(), this.getClass().getAnnotation(ItemProperties.class).name()), true);
        return false;
    }

    public void handleImage(MessageReceivedEvent event) {
        User user = Server.servers.get(event.getGuild().getIdLong()).getUsers().get(event.getAuthor().getIdLong());
        if(user.getItemAmount(new ImageLicense()) >= event.getMessage().getAttachments().size()) {
            user.removeItemFromInventory(new ImageLicense(), event.getMessage().getAttachments().size());
        } else {
            event.getMessage().delete().queue();
        }
    }
}
