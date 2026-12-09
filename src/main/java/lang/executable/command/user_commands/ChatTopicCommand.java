package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "topic",
        permissions = Executable.Permissions.USER,
        description = "Stelle eine Frage an den Chat!",
        optionType = {OptionType.STRING, OptionType.BOOLEAN},
        optionName = {"thema", "anonym"},
        optionDesc = {"Die Frage/das Thema an den Chat", "Anonym"},
        optionRequired = {true, false},
        embed = "Chat Thema")
public class ChatTopicCommand extends UserCommand {

    private String topic = "";
    private boolean anon = false;

    public ChatTopicCommand() {}

    public ChatTopicCommand(SlashCommandInteractionEvent event) {
        super(event);
        topic = event.getOption("thema").getAsString();
        anon = !event.getOptionsByName("anonym").isEmpty()
                && event.getOption("anonym").getAsBoolean();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ChatTopicCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsLevel(5) && cooldownUp(server.getTopicCooldown()) && isCorrectChannel(Server.IdKeys.XP_CHANNEL);
    }

    @Override
    public boolean use() {
        List<Message> pinned =
                event.getMessageChannel().retrievePinnedMessages().complete();
        event.getMessageChannel().unpinMessageById(pinned.get(0).getIdLong()).queue();
        Message message = event.getMessageChannel()
                .sendMessageEmbeds(EmbedFactory.topicEmbed(topic, anon ? null : event.getMember()))
                .complete();
        event.reply("Chat-Topic erfolgreich erstellt.").setEphemeral(true).queue();
        event.getMessageChannel().pinMessageById(message.getIdLong()).queue();
        if (anon) {
            Messenger.log(
                    server,
                    EmbedFactory.log(
                            "Chat-Topic (anonym) von " + event.getMember().getEffectiveName(),
                            event.getMember().getAvatarUrl(),
                            Messages.Team.TOPIC,
                            event.getMember().getAsMention(),
                            topic));
        }
        server.setTopicCooldown(new Cooldown(Cooldown.Type.TOPIC));
        return true;
    }
}
