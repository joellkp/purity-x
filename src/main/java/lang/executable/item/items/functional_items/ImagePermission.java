package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "option_374",
        alias = { "option_273", "Hinweis 274", "imagepermission" },
        emote = "<:icon_400188:400188>",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0,
        imageUrl = "https://example.invalid/resource/375"
)
public class ImagePermission extends FunctionalItem {

    public ImagePermission() {}

    public ImagePermission(int amount) {
        super(amount);
    }

    public ImagePermission(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ImagePermission();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ImagePermission(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        if(!user.getCooldowns().containsKey(CooldownType.IMAGE_PERMISSION)) {
            user.getCooldowns().put(CooldownType.IMAGE_PERMISSION, new Cooldown(CooldownType.IMAGE_PERMISSION, CooldownType.IMAGE_PERMISSION.getDuration().multipliedBy(amount)));
        } else {
            user.getCooldown(CooldownType.IMAGE_PERMISSION).extend(CooldownType.IMAGE_PERMISSION.getDuration().multipliedBy(amount));
        }
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.IMAGEPERMISSION_SUCCESS, amount, ImagePermission.class.getAnnotation(ItemProperties.class).emote(), user.getCooldown(CooldownType.IMAGE_PERMISSION).getExpireTime().toEpochSecond()), false);
        user.removeItemFromInventory(this, amount - 1);
        return true;
    }
}
