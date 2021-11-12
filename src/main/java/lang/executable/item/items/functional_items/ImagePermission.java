package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Hinweis 272",
        alias = { "option_273", "Hinweis 274", "imagepermission" },
        emote = "value_257",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0
)
public class ImagePermission extends Item {

    public ImagePermission() {}

    public ImagePermission(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ImagePermission();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ImagePermission(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(!user.getCooldowns().containsKey(CooldownType.IMAGE_PERMISSION)) {
            user.getCooldowns().put(CooldownType.IMAGE_PERMISSION, new Cooldown(CooldownType.IMAGE_PERMISSION));
        } else {
            user.getCooldown(CooldownType.IMAGE_PERMISSION).extend(CooldownType.IMAGE_PERMISSION.getDuration());
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 275" + user.getCooldown(CooldownType.IMAGE_PERMISSION).getExpireTime())).queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
