package lang.executable.item.items.functional_items;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "value_264",
        alias = { "value_265", "option_266", "imagelicensebox" },
        emote = "value_267",
        description = " ",
        sellValue = 500.0,
        shopPrice = 2000.0
)
public class ImageLicenseBox extends Item {

    public ImageLicenseBox() {}

    public ImageLicenseBox(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ImageLicenseBox();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ImageLicenseBox(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        int amount = (int) event.getOptionsByName("amount").get(0).getAsDouble() == 0 ? 1 : (int) event.getOptionsByName("amount").get(0).getAsDouble();

        if(user.getItemAmount(new ImageLicenseBox()) >= amount) {

            System.out.println("Hinweis 268" + amount);

            user.addItemToInventory(new ImageLicense(), 5 * amount);
            user.removeItemFromInventory(new ImageLicenseBox(), amount - 1);

            event.reply("Hinweis 269" + 5 * amount + "Hinweis 270").queue();
        } else {
            event.reply("Hinweis 271").queue();
        }

        return true;

    }

    @Override
    public void reply() {

    }
}
