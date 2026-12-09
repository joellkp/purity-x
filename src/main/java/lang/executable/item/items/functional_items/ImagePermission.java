package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Cooldown;

@ItemProperties(
        name = "Medienrecht (30d)",
        alias = {"medienrecht", "medienrecht (30 tage)", "mediapermission", "mediarecht", "mr"},
        emote = "🖼️",
        description = " ",
        usable = true,
        sellValue = 5000.0,
        shopPrice = 10000.0)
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
        if (!user.getCooldowns().containsKey(Cooldown.Type.IMAGE_PERMISSION)) {
            user.getCooldowns()
                    .put(
                            Cooldown.Type.IMAGE_PERMISSION,
                            new Cooldown(
                                    Cooldown.Type.IMAGE_PERMISSION,
                                    Cooldown.Type.IMAGE_PERMISSION.getDuration().multipliedBy(amount)));
        } else {
            user.getCooldown(Cooldown.Type.IMAGE_PERMISSION)
                    .extend(Cooldown.Type.IMAGE_PERMISSION.getDuration().multipliedBy(amount));
        }
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        command,
                        Messages.IMAGEPERMISSION_SUCCESS,
                        amount,
                        Item.emoji(ImagePermission.class),
                        user.getCooldown(Cooldown.Type.IMAGE_PERMISSION)
                                .getExpireTime()
                                .toEpochSecond()),
                false);
        user.removeItemFromInventory(this, amount - 1);
        return true;
    }
}
