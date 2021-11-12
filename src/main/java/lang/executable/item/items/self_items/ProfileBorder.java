package lang.executable.item.items.self_items;

import constants.Constants;
import constants.ConstantsBorderRoles;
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
        name = "Profilwähler",
        alias = { "rahmen", "profilrahmen", "profilechooser", "pw", "profileborder" },
        emote = "value_291",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 25000.0
)
public class ProfileBorder extends Item {

    public ProfileBorder() {}

    public ProfileBorder(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new ProfileBorder();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new ProfileBorder(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        List<Long> roleList = event.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        Map<String, Long> roleMap = server.getRoleBorderMap();

        event.replyEmbeds(EmbedFactory.embedProfileBorder(event.getUser().getName()))
                .addActionRows(
                        ActionRow.of(
                                Button.secondary(
                                                ConstantsBorderRoles.DEFAULT.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.DEFAULT.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.DEFAULT.toString() + 1))),
                                Button.secondary(
                                                ConstantsBorderRoles.ONE.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.ONE.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.ONE.toString() + 1))),
                                Button.secondary(
                                                ConstantsBorderRoles.TWO.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.TWO.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.TWO.toString() + 1)))),
                        ActionRow.of(
                                Button.secondary(
                                                ConstantsBorderRoles.THREE.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.THREE.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.THREE.toString() + 1))),
                                Button.secondary(
                                                ConstantsBorderRoles.FOUR.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.FOUR.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.FOUR.toString() + 1))),
                                Button.secondary(
                                                ConstantsBorderRoles.FIVE.toString(),
                                                Emoji.fromUnicode(ConstantsBorderRoles.FIVE.getEmote()))
                                        .withDisabled(roleList.contains(roleMap.get(ConstantsBorderRoles.FIVE.toString() + 1)))))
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

            String border = buttonId.split(" ")[1];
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
                roleAddList.add(newEvent.getGuild().getRoleById(server.getRoleBorderMap().get(border + i)));
            }

            for(Role roleRemove : roleRemoveList) {
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), roleRemove).complete();
            }
            for(Role roleAdd : roleAddList) {
                newEvent.getGuild().addRoleToMember(newEvent.getUser().getIdLong(), roleAdd).complete();
            }

            newEvent.editMessageEmbeds(EmbedFactory.embedProfileBorderSuccess(newEvent.getUser().getName()))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("Hinweis 286" + border, "Bestätigen").asDisabled(),
                                    Button.danger("Hinweis 287" + border, "Abbrechen").asDisabled()))
                    .queue();
            user.removeItemFromInventory(new ProfileBorder(), 1);
            return true;

        } else if(buttonId.startsWith("no")) {

            String title = "Hinweis 71" + newEvent.getUser().getName();

            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(title)).queue();
            return true;

        } else {

            newEvent.editMessageEmbeds(EmbedFactory.embedProfileBorderState_0(newEvent.getUser().getName(), buttonId))
                    .setActionRows(
                            newEvent.getMessage().getActionRows().get(0),
                            newEvent.getMessage().getActionRows().get(1),
                            ActionRow.of(
                                    Button.success("Hinweis 286" + buttonId, "Bestätigen").asEnabled(),
                                    Button.danger("Hinweis 287" + buttonId, "Abbrechen").asEnabled()))
                    .queue();

            return false;
        }
    }


}
