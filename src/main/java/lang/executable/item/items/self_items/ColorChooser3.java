package lang.executable.item.items.self_items;

import constants.Constants;
import io.messenger.*;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ItemProperties(
        name = "Farbwähler III",
        alias = { "farbwähler 3", "fw3", "colorchooser 3", "colorchooser iii", "colorchooser3" },
        emote = "<:icon_400182:400182>", //":paintbrush:",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class ColorChooser3 extends Item {

    private transient String hex = null;
    private transient Color color = null;

    public ColorChooser3() {}

    public ColorChooser3(UseItemCommand command) {
        super(command);
        hex = event.getOptionsByName("nachricht").isEmpty() ? null : event.getOption("nachricht").getAsString();
    }

    @Override
    public Item newInstance() {
        return new ColorChooser3();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ColorChooser3(command);
    }

    @Override
    public boolean isEligible() {
        return isHexCode();
    }

    @Override
    public boolean use() {
        if(hex == null) {
            response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER3_QUESTION_HEX);
            Messenger.respond(this, event, List.of(response));
        } else {
            color = Color.decode(hex);
            response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER3_QUESTION, hex);
            ActionRow buttons = ActionRowFactory.acceptButtons("Färben", null);
            Messenger.respond(this, event, response, buttons, SessionResponseType.BUTTON).setState(SessionState.STATE_1);
        }
        return false;
    }

    @Override
    public boolean state_0() {
        MessageReceivedEvent newEvent = (MessageReceivedEvent) session.getNewEvent();
        hex = newEvent.getMessage().getContentRaw();
        if(isEligible()) {
            color = Color.decode(hex);
            response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER3_QUESTION, hex);
            ActionRow buttons = ActionRowFactory.acceptButtons("Färben", null);
            Messenger.edit(this, SessionState.STATE_1, List.of(response), List.of(buttons), SessionResponseType.BUTTON);
        }
        return false;
    }

    @Override
    public boolean state_1() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("yes")) {
            List<Long> roleList = newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
            List<Long> serverColorRoles = new ArrayList<>(server.getRoleColorMap().values());
            roleList.retainAll(serverColorRoles);
            Role roleRemove = null;
            if(!roleList.isEmpty()) {
                roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
            }
            Role role = newEvent.getGuild().createRole().setColor(color).setName(Constants.CUSTOM_ROLE_NAME).setMentionable(false).complete();
            newEvent.getGuild().modifyRolePositions().selectPosition(role).moveTo(newEvent.getGuild().getRoles().size() - 4).complete();

            if(roleRemove != null && server.getRoleColorMap().containsKey("custom " + user.getUserId()) && roleRemove.getIdLong() == server.getRoleColorMap().get("custom " + user.getUserId())) {
                server.getRoleColorMap().remove("custom " + user.getUserId());
                roleRemove.delete().complete();
            } else if(roleRemove != null){
                user.setPreviousColorRoleId(roleRemove.getIdLong());
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
            }
            server.getRoleColorMap().put("custom " + user.getUserId(), role.getIdLong());
            newEvent.getGuild().addRoleToMember(user.getUserId(), role).complete();

            Messenger.edit(newEvent, EmbedFactory.successResponse(command, Messages.COLORCHOOSER_SUCCESS), ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
            user.removeItemFromInventory(new ColorChooser3(), 1);
        } else {
            Messenger.edit(newEvent, EmbedFactory.cancelResponse(command), ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        }
        return true;
    }

    public boolean isHexCode() {
        if(event.getOptionsByName("nachricht").isEmpty() && hex == null) {
            return true;
        }

        try {
            if (hex.startsWith("#") && hex.length() == 7) {
                color = Color.decode(hex);
                return true;
            }
        } catch (Exception ignored) {
            response = EmbedFactory.errorResponse(command, ErrorMessages.INVALID_HEX);
            return false;
        }
        response = EmbedFactory.errorResponse(command, ErrorMessages.INVALID_HEX);
        return false;
    }
}
