package lang.executable.command;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import java.util.List;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = {"name"},
        permissions = {Executable.Permissions.USER},
        description = "Description",
        optionType = {OptionType.USER},
        optionName = {"optionname"}, // has to be lowercase
        optionDesc = {"Option Description"},
        optionRequired = {false},
        optionRange = {"min,max"},
        optionChoices = {"a, b, c"},
        optionAutocomplete = {false})
public abstract class Command extends Executable implements CommandFactory {

    protected SlashCommandInteractionEvent event;
    protected MessageEmbed response;
    protected Server server;
    protected User user;

    public Command() {}

    public Command(SlashCommandInteractionEvent event) {
        super();
        this.event = event;
        this.server = Server.servers.get(event.getGuild().getIdLong());
        this.user = server.getUsers().get(event.getUser().getIdLong());
    }

    public boolean userIsNotSelf(Long userId) {
        if (user.getUserId() != userId) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.SELF_TAG);
        return false;
    }

    public boolean userIsNotSelf(List<Member> users) {
        for (Member member : users) {
            if (!userIsNotSelf(member.getIdLong())) {
                return false;
            }
        }
        return true;
    }

    public boolean userIsNotBot() {
        if (!event.getOptionsByName("user").isEmpty()
                && event.getOptionsByName("user").get(0).getAsUser().isBot()) {
            response = EmbedFactory.errorResponse(this, Messages.Errors.USER_IS_BOT);
            return false;
        }
        return true;
    }

    public boolean userIsLevel(int level) {
        if (user.getLevel() >= level) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.USER_NOT_LEVEL, level);
        return false;
    }

    public boolean amountIsBetween(int amount, int a, int b) {
        if (amount >= a && amount <= b) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.AMOUNT_INCORRECT, a, b);
        return false;
    }

    public boolean cooldownUp(Cooldown cooldown) {
        if (cooldown != null && cooldown.isExpired()) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.COOLDOWN_NOT_UP,
                cooldown.getCooldownType().getName(),
                cooldown.getExpireTime().toEpochSecond());
        return false;
    }

    public boolean cooldownUp(Cooldown.Type type) {
        if (!user.getCooldowns().containsKey(type) || user.getCooldown(type).isExpired()) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this,
                Messages.Errors.COOLDOWN_NOT_UP,
                type.getName(),
                user.getCooldown(type).getExpireTime().toEpochSecond());
        return false;
    }

    public boolean userIsNotTeam(Member member) {
        if (!server.getIds(Server.IdKeys.TEAM_MEMBER).contains(member.getIdLong())) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.IS_TEAM_MEMBER, member.getAsMention());
        return false;
    }

    public boolean userIsNotTeam(List<Member> users) {
        for (Member member : users) {
            if (!userIsNotTeam(member)) {
                return false;
            }
        }
        return true;
    }

    public boolean isCorrectChannel(Server.IdKeys key) {
        if (server.getIds(key).contains(event.getChannel().getIdLong())) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.WRONG_CHANNEL);
        return false;
    }

    public SlashCommandInteractionEvent getEvent() {
        return event;
    }

    public void setEvent(SlashCommandInteractionEvent event) {
        this.event = event;
    }

    public MessageEmbed getResponse() {
        return response;
    }

    public void setResponse(MessageEmbed response) {
        this.response = response;
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public interface AutoComplete {

        void autocomplete(CommandAutoCompleteInteractionEvent event, User user, Server server);
    }
}
