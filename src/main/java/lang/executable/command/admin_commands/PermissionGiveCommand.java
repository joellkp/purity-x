package lang.executable.command.admin_commands;

import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.Locale;

@CommandProperties(
        names = "permit",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "permission" },
        optionDesc = { "User", "Permission" },
        optionRequired = { true, true }
)
public class PermissionGiveCommand extends AdminCommand {

    public PermissionGiveCommand() {}

    public PermissionGiveCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new PermissionGiveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        try {
            Permissions permission = Permissions.valueOf(event.getOptionsByName("permission").get(0).getAsString().toUpperCase(Locale.ROOT));
            if(user.getPermissions().contains(permission)) {
                user.removePermission(permission);
                event.reply("Hinweis 156" + permission + "Hinweis 157" + event.getOptionsByName("user").get(0).getAsUser().getName() + "`.").queue();
            } else {
                user.addPermission(permission);
                event.reply("Hinweis 158" + permission + "Hinweis 159" + event.getOptionsByName("user").get(0).getAsUser().getName() + "`.").queue();
            }
        } catch(IllegalArgumentException e) {
            event.reply("Hinweis 160" + event.getOptionsByName("permission").get(0).getAsString().toUpperCase() + "Hinweis 161").queue();
        }

        return true;
    }

    @Override
    public void reply() {

    }
}
