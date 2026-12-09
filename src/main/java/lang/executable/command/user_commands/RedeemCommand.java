package lang.executable.command.user_commands;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.GoldenPin;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.XpBoost;
import lang.executable.item.items.self_items.ProfileBorder;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import util.EmbedUtil;

@CommandProperties(
        names = "redeem",
        permissions = Executable.Permissions.USER,
        description =
                "(Ab Level 5, einmalig) Wähle den User aus, der dich auf den Server geholt hat für eine Belohnung.",
        optionType = {OptionType.USER},
        optionName = {"user"},
        optionDesc = {"Der User, welcher dich geworben hat."},
        optionRequired = {true},
        embed = "Freundschafts-Werbe-Aktion")
public class RedeemCommand extends UserCommand {

    private User mentionedUserD = null;

    public RedeemCommand() {}

    public RedeemCommand(SlashCommandInteractionEvent event) {
        super(event);
        mentionedUserD = event.getOptionsByName("user").get(0).getAsUser();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new RedeemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotSelf(mentionedUser.getUserId()) && userIsNotBot() && userNotRedeemed() && userIsLevel(5);
    }

    @Override
    public boolean use() {
        user.setRedeemed(true);
        user.addItemToInventory(new Lootbox(), 1);
        mentionedUser.setRedeemCount(mentionedUser.getRedeemCount() + 1);
        List<Item> itemList = new ArrayList<>(List.of(new Lootbox()));

        switch (mentionedUser.getRedeemCount()) {
            case 5, 15, 25, 35, 45, 55, 65 -> {
                itemList.remove(0);
                itemList.add(new Lootbox(5));
            }
            case 10 -> itemList.add(new GoldenPin(3));
            case 20 -> itemList.add(new XpBoost(3));
            case 30 -> itemList.add(new ProfileBorder(1));
        }
        mentionedUser.addItemsToInventory(itemList);
        String itemString = EmbedUtil.itemsToStringLine(EmbedUtil.sortItemList(itemList));

        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.REDEEM_SUCCESS,
                        mentionedUserD.getAsMention(),
                        Constants.GREENDOT_EMOTE,
                        Item.emoji(Lootbox.class),
                        Lootbox.class.getAnnotation(ItemProperties.class).name(),
                        Constants.GREENDOT_EMOTE,
                        mentionedUserD.getAsMention(),
                        mentionedUser.getRedeemCount(),
                        itemString),
                false);

        return true;
    }

    public boolean userNotRedeemed() {
        if (!user.isRedeemed()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ALREADY_REDEEMED);
        return false;
    }
}
