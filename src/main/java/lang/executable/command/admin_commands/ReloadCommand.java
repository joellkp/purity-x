package lang.executable.command.admin_commands;

import constants.Constants;
import io.db.DataManager;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "reload",
        permissions = {Executable.Permissions.OWNER},
        description = "[ADMIN-Befehl]",
        optionType = {OptionType.STRING, OptionType.CHANNEL},
        optionName = {"messageid", "channelid"},
        optionDesc = {"Nachrichten ID", "Channel ID"},
        optionRequired = {true, false},
        embed = "Reload")
public class ReloadCommand extends AdminCommand {

    private long messageId = 0L;
    private MessageChannel channel = null;

    public ReloadCommand() {}

    public ReloadCommand(SlashCommandInteractionEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOptionsByName("messageid").get(0).getAsString());
        channel = event.getOptionsByName("channelid").isEmpty()
                ? event.getMessageChannel()
                : event.getOptionsByName("channelid").get(0).getAsChannel().asGuildMessageChannel();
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

        java.nio.file.Path snapshot = null;
        try {
            var attachments = channel.retrieveMessageById(messageId).complete().getAttachments();
            if (attachments.isEmpty()) throw new java.io.IOException("No save file attached");
            var directory = java.nio.file.Files.createDirectories(java.nio.file.Path.of(Constants.TEMP));
            snapshot = java.nio.file.Files.createTempFile(directory, "reload-", ".json");
            attachments.get(0).getProxy().downloadToFile(snapshot.toFile()).join();
            Server restored = DataManager.loadServerFromFile(snapshot.toFile());
            if (restored.getServerId() != server.getServerId()) {
                throw new java.io.IOException("Save belongs to a different guild");
            }
            for (Member member : event.getGuild().getMembers()) {
                restored.getUsers().computeIfAbsent(member.getIdLong(), User::new);
            }
            restored.initialize();
            synchronized (DataManager.class) {
                Server.servers.replace(server.getServerId(), restored);
            }
            Messenger.respond(
                    event,
                    EmbedFactory.teamEmbed(
                            this, Messages.Team.RELOAD, event.getUser().getAsMention()),
                    true);
            return true;
        } catch (java.io.IOException | RuntimeException e) {
            event.reply("Der gespeicherte Serverstand konnte nicht geladen werden.")
                    .setEphemeral(true)
                    .queue();
            return false;
        } finally {
            if (snapshot != null) {
                try {
                    java.nio.file.Files.deleteIfExists(snapshot);
                } catch (java.io.IOException e) {
                    System.err.println("Could not remove temporary restore file");
                }
            }
        }
    }
}
