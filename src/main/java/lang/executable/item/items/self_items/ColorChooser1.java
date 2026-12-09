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
        name = "Farbwähler I",
        alias = {"farbwähler 1", "fw1", "colorchooser 1", "colorchooser i", "colorchooser1"},
        emote = "🎨", // "\uD83D\uDD8C",
        description = " ",
        usable = true,
        sellValue = 250.0,
        shopPrice = 1000.0)
public class ColorChooser1 extends Item {

    protected transient Constants.ColorRoles selectedOption;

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
        ActionRow selectMenu = ActionRowFactory.colorChooserSelection(1, this, selectedOption);
        response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER_QUESTION);

        Messenger.respond(this, event, response, List.of(selectMenu), Session.ResponseType.SELECTION);

        return false;
    }

    @Override
    public boolean state_0() {
        if (session.getReceivedResponseType().equals(Session.ResponseType.SELECTION)) {
            return state_0Selection(1);
        } else {
            user.removeItemFromInventory(new ColorChooser1(), 1);
            return state_0Button();
        }
    }

    public boolean state_0Selection(int grade) {
        StringSelectInteractionEvent newEvent = (StringSelectInteractionEvent) session.getNewEvent();
        selectedOption = Constants.ColorRoles.valueOfS(
                newEvent.getInteraction().getSelectedOptions().get(0).getValue());
        response = EmbedFactory.colorChooseEmbed(selectedOption, this);
        ActionRow selectMenu = ActionRowFactory.colorChooserSelection(grade, this, selectedOption);
        ActionRow button =
                ActionRowFactory.emoteButton("Färben", "yes", Emoji.fromFormatted(selectedOption.getEmote()));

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
        List<Long> serverColorRoles = new ArrayList<>(
                server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).values());
        roleList.retainAll(serverColorRoles);
        Role roleRemove = null;
        if (!roleList.isEmpty()) {
            roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
        }
        Role roleAdd = newEvent.getGuild()
                .getRoleById(
                        server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).get(selectedOption.toString()));

        if (roleRemove != null
                && server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).containsKey("custom " + user.getUserId())
                && roleRemove.getIdLong()
                        == server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).get("custom " + user.getUserId())) {
            server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).remove("custom " + user.getUserId());
            roleRemove.delete().complete();
        } else if (roleRemove != null) {
            newEvent.getGuild()
                    .removeRoleFromMember(UserSnowflake.fromId(user.getUserId()), roleRemove)
                    .complete();
        }

        newEvent.getGuild().addRoleToMember(newEvent.getUser(), roleAdd).complete();
        user.setPreviousColorRole(selectedOption);

        Messenger.edit(
                newEvent,
                EmbedFactory.successResponse(command, Messages.COLORCHOOSER_SUCCESS),
                List.of(newEvent.getMessage().getActionRows().get(1).asDisabled()));

        return true;
    }
}
