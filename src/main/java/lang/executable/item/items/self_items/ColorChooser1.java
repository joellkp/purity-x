package lang.executable.item.items.self_items;

import constants.ConstantsColorRoles;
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
        name = "Farbwähler I",
        alias = { "farbwähler 1", "fw1", "colorchooser 1", "colorchooser i", "colorchooser1" },
        emote = "<:icon_400195:400195>", //"\uD83D\uDD8C",
        description = " ",
        sellValue = 250.0,
        shopPrice = 1000.0,
        imageUrl = "https://example.invalid/resource/381"
)
public class ColorChooser1 extends Item {

    protected transient ConstantsColorRoles selectedOption;

    public ColorChooser1() {}

    public ColorChooser1(int amount) {
        super(amount);
    }

    public ColorChooser1(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ColorChooser1();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ColorChooser1(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        ActionRow selectionMenu = ActionRowFactory.colorChooserSelection(1, this, selectedOption);
        response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER_QUESTION);

        Messenger.respond(this, event, response, selectionMenu, SessionResponseType.SELECTION);

        return false;
    }

    @Override
    public boolean state_0() {
        if(session.getReceivedResponseType().equals(SessionResponseType.SELECTION)) {
            return state_0Selection(1);
        } else {
            user.removeItemFromInventory(new ColorChooser1(), 1);
            return state_0Button();
        }
    }

    public boolean state_0Selection(int grade) {
        SelectionMenuEvent newEvent = (SelectionMenuEvent) session.getNewEvent();
        selectedOption = ConstantsColorRoles.valueOfS(newEvent.getInteraction().getSelectedOptions().get(0).getValue());
        response = EmbedFactory.colorChooseEmbed(selectedOption, this);
        ActionRow selectionMenu = ActionRowFactory.colorChooserSelection(grade, this, selectedOption);
        ActionRow button = ActionRowFactory.emoteButton("Färben", "yes", Emoji.fromMarkdown(selectedOption.getEmote()));

        Messenger.edit(this, newEvent, SessionState.DEFAULT, response, List.of(selectionMenu, button), SessionResponseType.SELECTION, SessionResponseType.BUTTON);

        return false;
    }

    public boolean state_0Button() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        List<Long> roleList = newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        List<Long> serverColorRoles = new ArrayList<>(server.getRoleColorMap().values());
        roleList.retainAll(serverColorRoles);
        Role roleRemove = null;
        if (!roleList.isEmpty()) {
            roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
        }
        Role roleAdd = newEvent.getGuild().getRoleById(server.getRoleColorMap().get(selectedOption.toString()));

        if(roleRemove != null && server.getRoleColorMap().containsKey("custom " + user.getUserId()) && roleRemove.getIdLong() == server.getRoleColorMap().get("custom " + user.getUserId())) {
            server.getRoleColorMap().remove("custom " + user.getUserId());
            roleRemove.delete().complete();
        } else if (roleRemove != null) {
            newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
        }

        newEvent.getGuild().addRoleToMember(newEvent.getUser().getIdLong(), roleAdd).complete();
        user.setPreviousColorRole(selectedOption);

        Messenger.edit(newEvent, EmbedFactory.successResponse(command, Messages.COLORCHOOSER_SUCCESS), ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(1)));

        return true;
    }
}
