package lang.executable.item.items.functional_items;

import lang.Server;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

@ItemProperties(
        name = "option_262",
        alias = { "option_263", "imagelicense" },
        emote = "value_257",
        description = " ",
        sellValue = 100.0,
        shopPrice = 500.0
)
public class ImageLicense extends Item {

    public ImageLicense() {}

    public ImageLicense(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ImageLicense();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ImageLicense(event);
    }

    @Override
    public boolean isEligible() {
        return false;
    }

    @Override
    public boolean use() {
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
