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
        name = "Farbwähler II",
        alias = { "farbwähler 2", "fw2", "colorchooser 2", "colorchooser ii", "colorchooser2" },
        emote = "value_285",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0
)
public class ColorChooser2 extends Item {

    public ColorChooser2() {}

    public ColorChooser2(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ColorChooser2();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ColorChooser2(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        List<Long> roleList = event.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        Map<String, Long> roleMap = server.getRoleColorMap();

        event.replyEmbeds(EmbedFactory.embedColorChooser(event.getUser().getName(), 2))
                .addActionRows(
                        ActionRow.of(
                                Button.secondary(
                                                ConstantsColorRoles.II_WHITE.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_WHITE.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_WHITE.toString()))),
                                Button.secondary(
                                                ConstantsColorRoles.II_GREEN.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_GREEN.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_GREEN.toString()))),
                                Button.secondary(
                                                ConstantsColorRoles.II_BLACK.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_BLACK.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_BLACK.toString())))),
                        ActionRow.of(
                                Button.secondary(
                                                ConstantsColorRoles.II_ORANGE.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_ORANGE.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_ORANGE.toString()))),
                                Button.secondary(
                                                ConstantsColorRoles.II_RED.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_RED.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_RED.toString()))),
                                Button.secondary(
                                                ConstantsColorRoles.II_PINK.toString(),
                                                Emoji.fromMarkdown(ConstantsColorRoles.II_PINK.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsColorRoles.II_PINK.toString())))))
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
            } else if(roleRemove != null){
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
            }

            newEvent.getGuild().addRoleToMember(newEvent.getUser().getIdLong(), roleAdd).complete();

            newEvent.editMessageEmbeds(EmbedFactory.embedColorChooserSuccess(newEvent.getUser().getName(), emojiImageUrl, role.getColor(), 2))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("Hinweis 286" + color, "Färben").asDisabled(),
                                    Button.danger("Hinweis 287" + color, "Abbrechen").asDisabled()))
                    .queue();
            user.removeItemFromInventory(new ColorChooser2(), 1);
            return true;

        } else if(buttonId.startsWith("no")) {

            String title = "Hinweis 289" + newEvent.getUser().getName();

            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(title)).queue();
            return true;

        } else {

            ConstantsColorRoles color = ConstantsColorRoles.findRoleWithString(buttonId);
            String emojiImageUrl = newEvent.getJDA().getEmoteById(color.getEmoteId()).getImageUrl();

            newEvent.editMessageEmbeds(EmbedFactory.embedColorChooserState_0(newEvent.getUser().getName(), emojiImageUrl, 2))
                    .setActionRows(
                            newEvent.getMessage().getActionRows().get(0),
                            newEvent.getMessage().getActionRows().get(1),
                            ActionRow.of(
                                    Button.success("Hinweis 286" + color, "Färben").asEnabled(),
                                    Button.danger("Hinweis 287" + color, "Abbrechen").asEnabled()))
                    .queue();

            return false;
        }
    }
}
