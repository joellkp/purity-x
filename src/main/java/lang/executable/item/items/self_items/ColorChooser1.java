package lang.executable.item.items.self_items;

import constants.ConstantsColorRoles;
import io.messenger.EmbedFactory;
import lang.Server;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.Emoji;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ItemProperties(
        name = "Farbwähler I",
        alias = { "farbwähler 1", "fw1", "colorchooser 1", "colorchooser i", "colorchooser1" },
        emote = "value_285",
        description = " ",
        sellValue = 250.0,
        shopPrice = 1000.0
)
public class ColorChooser1 extends Item {

    public ColorChooser1() {}

    public ColorChooser1(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ColorChooser1();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ColorChooser1(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        List<Long> roleList = event.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        Map<String, Long> roleMap = server.getRoleColorMap();

        event.replyEmbeds(EmbedFactory.embedColorChooser(event.getUser().getName(), 1))
                .addActionRow(
                    Button.secondary(
                            ConstantsColorRoles.I_DEFAULT.toString(),
                            Emoji.fromMarkdown(ConstantsColorRoles.I_DEFAULT.getEmote()))
                            .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.I_DEFAULT.toString()))),
                    Button.secondary(
                            ConstantsColorRoles.I_LIGHT_BLUE.toString(),
                            Emoji.fromMarkdown(ConstantsColorRoles.I_LIGHT_BLUE.getEmote()))
                            .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.I_LIGHT_BLUE.toString()))),
                    Button.secondary(
                            ConstantsColorRoles.I_CYAN.toString(),
                            Emoji.fromMarkdown(ConstantsColorRoles.I_CYAN.getEmote()))
                            .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.I_CYAN.toString()))),
                    Button.secondary(
                            ConstantsColorRoles.I_YELLOW.toString(),
                            Emoji.fromMarkdown(ConstantsColorRoles.I_YELLOW.getEmote()))
                            .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.I_YELLOW.toString()))),
                    Button.secondary(
                            ConstantsColorRoles.I_VIOLET.toString(),
                            Emoji.fromMarkdown(ConstantsColorRoles.I_VIOLET.getEmote()))
                            .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.I_VIOLET.toString()))))
                .queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    session = new Session(event.getUser().getIdLong(), event, this, interactionId, null, SessionResponseType.BUTTON);
                });
        return false;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        if(buttonId.startsWith("yes")) {

            String color = buttonId.split(" ")[1];
            List<Long> roleList = newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
            List<Long> serverColorRoles = new ArrayList<>(server.getRoleColorMap().values());
            roleList.retainAll(serverColorRoles);
            Role roleRemove = null;
            if(!roleList.isEmpty()) {
                roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
            }
            Role roleAdd = newEvent.getGuild().getRoleById(server.getRoleColorMap().get(color));
            ConstantsColorRoles role = ConstantsColorRoles.findRoleWithString(color);
            String emojiImageUrl = newEvent.getJDA().getEmoteById(role.getEmoteId()).getImageUrl();

            if(roleRemove != null && roleRemove.getIdLong() == server.getRoleColorMap().get("custom " + user.getUserId())) {
                server.getRoleColorMap().remove("custom " + user.getUserId());
                roleRemove.delete().complete();
            } else if(roleRemove != null) {
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
            }

            newEvent.getGuild().addRoleToMember(newEvent.getUser().getIdLong(), roleAdd).complete();


            newEvent.editMessageEmbeds(EmbedFactory.embedColorChooserSuccess(newEvent.getUser().getName(), emojiImageUrl, role.getColor(), 1))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("Hinweis 286" + color, "Färben").asDisabled(),
                                    Button.danger("Hinweis 287" + color, "Abbrechen").asDisabled()))
                    .queue();
            user.removeItemFromInventory(new ColorChooser1(), 1);
            return true;

        } else if(buttonId.startsWith("no")) {

            String title = "Hinweis 288" + newEvent.getUser().getName();

            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(title)).queue();
            return true;

        } else {

            ConstantsColorRoles color = ConstantsColorRoles.findRoleWithString(buttonId);
            String emojiImageUrl = newEvent.getJDA().getEmoteById(color.getEmoteId()).getImageUrl();

            newEvent.editMessageEmbeds(EmbedFactory.embedColorChooserState_0(newEvent.getUser().getName(), emojiImageUrl, 1))
                    .setActionRows(
                            newEvent.getMessage().getActionRows().get(0),
                            ActionRow.of(
                                    Button.success("Hinweis 286" + color, "Färben").asEnabled(),
                                    Button.danger("Hinweis 287" + color, "Abbrechen").asEnabled()))
                    .queue();

            return false;
        }
    }
}
