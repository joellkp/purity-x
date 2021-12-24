package lang.executable.item.items.self_items;

import constants.Constants;
import constants.ConstantsBorderRoles;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.entities.Emoji;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ItemProperties(
        name = "Profilwähler",
        alias = { "rahmen", "profilrahmen", "profilechooser", "pw", "profileborder" },
        emote = "<:icon_400197:400197>",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0,
        imageUrl = "https://example.invalid/resource/384"
)
public class ProfileBorder extends Item {

    private transient ConstantsBorderRoles selectedOption = null;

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
        ActionRow selectionMenu = ActionRowFactory.profileBorderSelection(this, selectedOption);
        response = EmbedFactory.askResponse(command, Messages.PROFILEBORDER_QUESTION);

        Messenger.respond(this, event, response, selectionMenu, SessionResponseType.SELECTION);
        return false;
    }

    @Override
    public boolean state_0() {
        if(session.getReceivedResponseType().equals(SessionResponseType.SELECTION)) {
            return state_0Selection();
        } else {
            user.removeItemFromInventory(new ColorChooser1(), 1);
            return state_0Button();
        }
    }

    public boolean state_0Selection() {
        SelectionMenuEvent newEvent = (SelectionMenuEvent) session.getNewEvent();
        selectedOption = ConstantsBorderRoles.valueOfS(newEvent.getInteraction().getSelectedOptions().get(0).getValue());
        response = EmbedFactory.profileBorderEmbed(selectedOption, this);
        ActionRow selectionMenu = ActionRowFactory.profileBorderSelection(this, selectedOption);
        ActionRow button = ActionRowFactory.emoteButton("Wechseln", "yes", Emoji.fromMarkdown(selectedOption.getEmote()));

        Messenger.edit(this, newEvent, SessionState.DEFAULT, response, List.of(selectionMenu, button), SessionResponseType.SELECTION, SessionResponseType.BUTTON);

        return false;
    }

    public boolean state_0Button() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        List<Long> roleList = newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        List<Long> serverBorderRoles = new ArrayList<>(server.getRoleBorderMap().values());
        roleList.retainAll(serverBorderRoles);
        List<Role> roleRemoveList = new ArrayList<>();
        if(!roleList.isEmpty()) {
            for(Long roleId : roleList) {
                roleRemoveList.add(newEvent.getGuild().getRoleById(roleId));
            }
        }
        List<Role> roleAddList = new ArrayList<>();
        for(int i = 1; i <= Constants.BORDER_ROLES_AMOUNT; i++) {
            roleAddList.add(newEvent.getGuild().getRoleById(server.getRoleBorderMap().get(selectedOption.toString() + i)));
        }

        for(Role roleRemove : roleRemoveList) {
            newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
        }
        for(Role roleAdd : roleAddList) {
            newEvent.getGuild().addRoleToMember(newEvent.getUser().getIdLong(), roleAdd).complete();
        }

        Messenger.edit(newEvent, EmbedFactory.successResponse(command, Messages.PROFILEBORDER_SUCCESS), ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(1)));

        user.removeItemFromInventory(new ProfileBorder(), 1);
        return true;
    }
}
