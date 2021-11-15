package lang.executable.item.items.self_items;

import constants.Constants;
import io.messenger.EmbedFactoryOld;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ItemProperties(
        name = "Farbwähler III",
        alias = { "farbwähler 3", "fw3", "colorchooser 3", "colorchooser iii", "colorchooser3" },
        emote = "value_285",
        description = " ",
        sellValue = 0.0,
        shopPrice = 0.0
)
public class ColorChooser3 extends Item {

    public ColorChooser3() {}

    public ColorChooser3(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ColorChooser3();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ColorChooser3(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        event.replyEmbeds(EmbedFactoryOld.embedColorChooser3(event.getUser().getName()))
                .queue((reply) -> {
                    long interactionId = reply.getInteraction().getIdLong();
                    long channelId = event.getTextChannel().getIdLong();
                    session = new Session(user.getUserId(), event, this, interactionId, channelId, SessionResponseType.MESSAGE);
                });
        return false;
    }

    @Override
    public boolean state_0() {

        MessageReceivedEvent newEvent = (MessageReceivedEvent) session.getNewEvent();
        String content = newEvent.getMessage().getContentRaw();

        if(content.startsWith("#")) {
            try {
                content = content.substring(0, 7);
                Color color = Color.decode(content);

                newEvent.getMessage().replyEmbeds(EmbedFactoryOld.embedColorChooser3State_0(newEvent.getAuthor().getName(), color))
                        .setActionRows(
                                ActionRow.of(
                                        Button.success("Hinweis 286" + content, "Färben").asEnabled(),
                                        Button.danger("Hinweis 287" + content, "Abbrechen").asEnabled()))
                        .queue((reply) -> {
                            long interactionId = reply.getMessageReference().getMessageIdLong();
                            session.update(SessionState.STATE_1, interactionId, null, SessionResponseType.BUTTON);
                        });


            } catch (Exception e) {
                newEvent.getMessage().replyEmbeds(EmbedFactoryOld.embedNoHexcode()).queue();
            }
        } else {
            newEvent.getMessage().replyEmbeds(EmbedFactoryOld.embedNoHexcode()).queue();
        }
        return false;
    }

    @Override
    public boolean state_1() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        if(buttonId.startsWith("yes")) {

            Color color = Color.decode(buttonId.split(" ")[1]);
            List<Long> roleList = newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
            List<Long> serverColorRoles = new ArrayList<>(server.getRoleColorMap().values());
            roleList.retainAll(serverColorRoles);
            Role roleRemove = null;
            if(!roleList.isEmpty()) {
                roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
            }

            Role role = newEvent.getGuild().createRole().setColor(color).setName(Constants.CUSTOM_ROLE_NAME).setMentionable(false).complete();
            newEvent.getGuild().modifyRolePositions().selectPosition(role).moveTo(newEvent.getGuild().getRoles().size() - 4).complete();

            if(roleRemove != null && roleRemove.getIdLong() == server.getRoleColorMap().get("custom " + user.getUserId())) {
                server.getRoleColorMap().remove("custom " + user.getUserId());
                roleRemove.delete().complete();
            } else if(roleRemove != null){
                user.setPreviousColorRoleId(roleRemove.getIdLong());
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
            }

            server.getRoleColorMap().put("custom " + user.getUserId(), role.getIdLong());
            newEvent.getGuild().addRoleToMember(user.getUserId(), role).complete();

            newEvent.editMessageEmbeds(EmbedFactoryOld.embedColorChooserSuccess(newEvent.getUser().getName(), "https://example.invalid/resource/290", color, 3))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("Hinweis 286" + color, "Färben").asDisabled(),
                                    Button.danger("Hinweis 287" + color, "Abbrechen").asDisabled()))
                    .queue();

            user.removeItemFromInventory(new ColorChooser3(), 1);
            return true;

        } else {
            return false;
        }
    }
}
