package lang.executable.command.admin_commands;

import constants.Constants;
import io.db.DataManager;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.io.File;


@CommandProperties(
        names = "reload",
        permissions = { Executable.Permissions.OWNER },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.STRING, OptionType.CHANNEL },
        optionName = { "messageid", "channelid" },
        optionDesc = { "Nachrichten ID", "Channel ID" },
        optionRequired = { true, false },
        embed = "Reload"
)
public class ReloadCommand extends AdminCommand {

    private long messageId = 0L;
    private MessageChannel channel = null;

    public ReloadCommand() {}

    public ReloadCommand(SlashCommandInteractionEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOptionsByName("messageid").get(0).getAsString());
        channel = event.getOptionsByName("channelid").isEmpty() ? event.getMessageChannel() : event.getOptionsByName("channelid").get(0).getAsChannel().asGuildMessageChannel();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ReloadCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        Messenger.respond(event, EmbedFactory.teamEmbed(this, Messages.Team.RELOAD, event.getUser().getAsMention()), true);

        PurityBot.timer.pause();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}

        File file = new File(Constants.TEMP + server.getServerId() + ".json");
        channel.retrieveMessageById(messageId).complete().getAttachments().get(0).getProxy().downloadToFile(file);
        Server reload = DataManager.loadServerFromFile(file);

        for(Member member : event.getGuild().getMembers()) {
            if(!reload.getUsers().containsKey(member.getIdLong())) {
                reload.getUsers().put(member.getIdLong(), new User(member.getIdLong()));
            }
        }
        reload.initialize();
        Server.servers.replace(reload.getServerId(), reload);

        PurityBot.timer.resume();

        return true;
    }



}
