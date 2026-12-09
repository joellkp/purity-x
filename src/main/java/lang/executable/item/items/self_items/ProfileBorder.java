package lang.executable.item.items.self_items;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lang.Server;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;

@ItemProperties(
        name = "Profilwähler",
        alias = {"rahmen", "profilrahmen", "profilechooser", "pw", "profileborder"},
        emote = "🔲",
        description = " ",
        usable = true,
        sellValue = 5000.0,
        shopPrice = 25000.0)
public class ProfileBorder extends Item {

    private transient Constants.BorderRoles selectedOption = null;

    public ProfileBorder() {}

    public ProfileBorder(int amount) {
        super(amount);
    }

    public ProfileBorder(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ProfileBorder();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ProfileBorder(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        ActionRow selectMenu = ActionRowFactory.profileBorderSelection(this, selectedOption);
        response = EmbedFactory.askResponse(command, Messages.PROFILEBORDER_QUESTION);

        Messenger.respond(this, event, response, List.of(selectMenu), Session.ResponseType.SELECTION);
        return false;
    }

    @Override
    public boolean state_0() {
        if (session.getReceivedResponseType().equals(Session.ResponseType.SELECTION)) {
            return state_0Selection();
        } else {
            user.removeItemFromInventory(new ColorChooser1(), 1);
            return state_0Button();
        }
    }

    public boolean state_0Selection() {
        StringSelectInteractionEvent newEvent = (StringSelectInteractionEvent) session.getNewEvent();
        selectedOption = Constants.BorderRoles.valueOfS(
                newEvent.getInteraction().getSelectedOptions().get(0).getValue());
        response = EmbedFactory.profileBorderEmbed(selectedOption, this);
        ActionRow selectMenu = ActionRowFactory.profileBorderSelection(this, selectedOption);
        ActionRow button =
                ActionRowFactory.emoteButton("Wechseln", "yes", Emoji.fromFormatted(selectedOption.getEmote()));

        Messenger.edit(
                this,
                newEvent,
                Session.State.DEFAULT,
                response,
                List.of(selectMenu, button),
                Session.ResponseType.SELECTION,
                Session.ResponseType.BUTTON);

        return false;
    }

    public boolean state_0Button() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        List<Long> roleList =
                newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        List<Long> serverBorderRoles = new ArrayList<>(
                server.getRoleMap().get(Server.IdKeys.ROLE_BORDER_MAP).values());
        roleList.retainAll(serverBorderRoles);
        List<Role> roleRemoveList = new ArrayList<>();
        if (!roleList.isEmpty()) {
            for (Long roleId : roleList) {
                roleRemoveList.add(newEvent.getGuild().getRoleById(roleId));
            }
        }
        List<Role> roleAddList = new ArrayList<>();
        for (int i = 1; i <= Constants.BORDER_ROLES_AMOUNT; i++) {
            roleAddList.add(newEvent.getGuild()
                    .getRoleById(server.getRoleMap()
                            .get(Server.IdKeys.ROLE_BORDER_MAP)
                            .get(selectedOption.toString() + i)));
        }

        for (Role roleRemove : roleRemoveList) {
            newEvent.getGuild()
                    .removeRoleFromMember(UserSnowflake.fromId(user.getUserId()), roleRemove)
                    .complete();
        }
        for (Role roleAdd : roleAddList) {
            newEvent.getGuild().addRoleToMember(newEvent.getUser(), roleAdd).complete();
        }

        Messenger.edit(
                newEvent,
                EmbedFactory.successResponse(command, Messages.PROFILEBORDER_SUCCESS),
                List.of(newEvent.getMessage().getActionRows().get(1).asDisabled()));

        user.removeItemFromInventory(new ProfileBorder(), 1);
        return true;
    }
}
