package lang.executable.item.items.self_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.awt.Color;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lang.Server;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.entities.emoji.CustomEmoji;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.managers.RoleManager;
import net.dv8tion.jda.api.requests.restaction.RoleAction;

@ItemProperties(
        name = "Farbwähler III",
        alias = {"farbwähler 3", "fw3", "colorchooser 3", "colorchooser iii", "colorchooser3"},
        emote = "🎨",
        description = " ",
        usable = true,
        sellValue = 0.0,
        shopPrice = 0.0)
public class ColorChooser3 extends Item {

    private transient String hexOption;
    private transient String nameOption;
    private transient String emoteOption;
    private transient Color color = null;
    private transient String name = "null";
    private transient Icon icon = null;
    private transient Role role = null;
    private transient EmojiUnion emoji = null;
    private transient List<Messages.Errors> inputErrorList = new ArrayList<>();

    public ColorChooser3() {}

    public ColorChooser3(int amount) {
        super(amount);
    }

    public ColorChooser3(UseItemCommand command) {

        super(command);
        hexOption = event.getOptionsByName("farbe").isEmpty()
                ? null
                : event.getOption("farbe").getAsString();
        nameOption = event.getOptionsByName("name").isEmpty()
                ? null
                : event.getOption("name").getAsString();
        emoteOption = event.getOptionsByName("icon").isEmpty()
                ? null
                : event.getOption("icon").getAsString();
        if (server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).containsKey("custom " + user.getUserId())) {
            role = event.getJDA()
                    .getRoleById(server.getRoleMap()
                            .get(Server.IdKeys.ROLE_COLOR_MAP)
                            .get("custom " + user.getUserId()));
        }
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

        checkNameOption();
        checkHexOption();
        checkIconOption();

        if ((name == null || nameOption.equals("invalid"))
                && (color == null || hexOption.equals("invalid"))
                && icon == null
                && (emoteOption == null || emoteOption.equals("invalid"))) {
            String errors =
                    inputErrorList.stream().map(Messages.Errors::getMessage).collect(Collectors.joining(""));
            response = EmbedFactory.errorResponse(command, Messages.Errors.NO_VALID_ARGUMENT, errors);
            return false;
        }
        return true;
    }

    @Override
    public boolean use() {
        response = EmbedFactory.colorChoose3Question(command, this);
        Messenger.respond(
                this,
                event,
                List.of(response, EmbedFactory.colorChoose3Preview(this)),
                List.of(ActionRowFactory.acceptButtons(role == null ? "Erstellen" : "Bearbeiten", null)),
                Session.ResponseType.BUTTON);
        return false;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("yes")) {
            if (role == null) {
                createNewCustomRole(newEvent);
            } else {
                editExistingRole();
            }
            Messenger.edit(
                    newEvent,
                    EmbedFactory.successResponse(command, Messages.COLORCHOOSER3_SUCCESS, role.getAsMention()),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        } else {
            Messenger.edit(
                    newEvent,
                    EmbedFactory.cancelResponse(command),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        }
        return true;
    }

    public void createNewCustomRole(ButtonInteractionEvent newEvent) {
        removePreviousRole(newEvent);

        RoleAction roleAction = newEvent.getGuild()
                .createRole()
                .setColor(color == null ? Color.decode("#000001") : color)
                .setName(name == null ? "default" : name);

        if (icon != null) {
            roleAction = roleAction.setIcon(icon);
        } else if (emoteOption != null) {
            roleAction = roleAction.setIcon(emoteOption);
        }

        role = roleAction.setMentionable(false).complete();
        newEvent.getGuild()
                .modifyRolePositions()
                .selectPosition(role)
                .moveBelow(event.getGuild().getRoleById(server.getId(Server.IdKeys.BIRTHDAY_ROLE)))
                .queue();
        server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).put("custom " + user.getUserId(), role.getIdLong());
        newEvent.getGuild()
                .addRoleToMember(UserSnowflake.fromId(user.getUserId()), role)
                .queue();
    }

    public void removePreviousRole(ButtonInteractionEvent newEvent) {
        List<Long> roleList =
                newEvent.getMember().getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        roleList.retainAll(server.getRoleMap().get(Server.IdKeys.ROLE_COLOR_MAP).values());
        if (!roleList.isEmpty()) {
            Role roleRemove = newEvent.getGuild().getRoleById(roleList.get(0));
            newEvent.getGuild()
                    .removeRoleFromMember(UserSnowflake.fromId(user.getUserId()), roleRemove)
                    .queue();
        }
    }

    public void editExistingRole() {
        RoleManager manager = role.getManager();
        if (name != null) {
            manager = manager.setName(name);
        }
        if (color != null) {
            manager = manager.setColor(color);
        }
        if (icon != null) {
            manager = manager.setIcon(icon);
        } else if (emoteOption != null) {
            manager = manager.setIcon(emoteOption);
        }
        manager.complete();
    }

    public void checkNameOption() {
        if (nameOption == null) {
            name = null;
            return;
        }

        if (nameOption.length() >= 30) {
            name = "invalid";
            inputErrorList.add(Messages.Errors.INVALID_NAME_LENGTH);
        }

        if (role != null && nameOption.equals(role.getName())) {
            name = "invalid";
            inputErrorList.add(Messages.Errors.INVALID_NAME_SAME);
        }

        if (!name.equals("invalid")) {
            name = nameOption;
        } else {
            name = null;
            nameOption = "invalid";
        }
    }

    public void checkHexOption() {
        if (hexOption == null) return;

        if (hexOption.equals("#000000")) {
            hexOption = "#000001";
        }

        if (role != null
                && String.format("#%06x", 0xFFFFFF & role.getColor().getRGB()).equalsIgnoreCase(hexOption)) {
            hexOption = "invalid";
            inputErrorList.add(Messages.Errors.INVALID_HEX_SAME);
        } else {
            try {
                if (hexOption.startsWith("#") && hexOption.length() == 7) {
                    color = Color.decode(hexOption);
                    return;
                } else {
                    inputErrorList.add(Messages.Errors.INVALID_HEX);
                }
            } catch (Exception ignored) {
                inputErrorList.add(Messages.Errors.INVALID_HEX);
            }
        }

        hexOption = "invalid";
        color = null;
    }

    public void checkIconOption() {
        if (emoteOption == null) return;

        try {
            emoji = Emoji.fromFormatted(emoteOption);
            if (emoji.getType() == Emoji.Type.UNICODE) {
                emoteOption = emoji.getName();
            } else if (!emoji.asCustom().isAnimated()
                    && !emoteOption.contains(" ")
                    && emoteOption.startsWith("<:")
                    && emoteOption.endsWith(">")
                    && emoteOption.split(":").length == 3) {
                icon = Icon.from(
                        new URL(CustomEmoji.ICON_URL.formatted(emoji.asCustom().getId(), "png")).openStream());
            } else {
                if (emoji.asCustom().isAnimated()) {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON_NOT_ANIMATED);
                } else if (emoteOption.split(":").length > 3) {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON_MULTIPLE);
                } else {
                    response = EmbedFactory.errorResponse(command, Messages.Errors.INVALID_ICON);
                }
            }
        } catch (Exception ignored) {
            emoteOption = "invalid";
            icon = null;
            inputErrorList.add(Messages.Errors.INVALID_ICON);
        }
    }

    public String getHexOption() {
        return hexOption;
    }

    public String getNameOption() {
        return nameOption;
    }

    public String getEmoteOption() {
        return emoteOption;
    }

    public Color getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public Icon getIcon() {
        return icon;
    }

    public List<Messages.Errors> getInputErrorList() {
        return inputErrorList;
    }

    public Role getRole() {
        return role;
    }

    public EmojiUnion getEmoji() {
        return emoji;
    }

    public void setEmoji(EmojiUnion emoji) {
        this.emoji = emoji;
    }
}
