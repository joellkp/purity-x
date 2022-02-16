package lang.executable.command;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.List;


@CommandProperties(
        names = { "name" },
        permissions = { Permissions.USER },
        description = "Description",
        optionType = { OptionType.USER },
        optionName = { "optionname" }, // has to be lowercase
        optionDesc = { "Option Description" },
        optionRequired = { false }
)
public abstract class Command extends Executable implements CommandFactory {

    protected SlashCommandEvent event;
    protected MessageEmbed response;
    protected Server server;
    protected User user;

    public Command() {}

    public Command(SlashCommandEvent event) {
        super();
        this.event = event;
        this.server = Server.servers.get(event.getGuild().getIdLong());
        this.user = server.getUsers().get(event.getUser().getIdLong());
    }

    public boolean userIsNotSelf(Long userId) {
        if(user.getUserId() != userId) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.SELF_TAG);
        return false;
    }

    public boolean userIsNotSelf(List<Member> users) {
        for(Member member : users) {
            if(!userIsNotSelf(member.getIdLong())) {
                return false;
            }
        }
        return true;
    }

    public boolean userIsNotBot() {
        if(!event.getOptionsByName("user").isEmpty() && event.getOptionsByName("user").get(0).getAsUser().isBot()) {
            response = EmbedFactory.errorResponse(this, ErrorMessages.USER_IS_BOT);
            return false;
        }
        return true;
    }

    public boolean userIsLevel(int level) {
        if(user.getLevel() >= level) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_NOT_LEVEL, level);
        return false;
    }

    public boolean amountIsBetween(int amount, int a, int b) {
        if(amount >= a && amount <= b) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.AMOUNT_INCORRECT, a, b);
        return false;
    }

    public boolean cooldownUp(Cooldown cooldown) {
        if(cooldown.expired()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.COOLDOWN_NOT_UP, cooldown.getCooldownType().getName(), cooldown.getExpireTime().toEpochSecond());
        return false;
    }

    public boolean cooldownUp(CooldownType cooldownType) {
        if(!user.getCooldowns().containsKey(cooldownType) || user.getCooldown(cooldownType).expired()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.COOLDOWN_NOT_UP, cooldownType.getName(), user.getCooldown(cooldownType).getExpireTime().toEpochSecond());
        return false;
    }

    public boolean userIsNotTeam(Member member) {
        if(!server.getTeamMemberIds().contains(member.getIdLong())) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.IS_TEAM_MEMBER, member.getAsMention());
        return false;
    }

    public boolean userIsNotTeam(List<Member> users) {
        for(Member member : users) {
            if(!userIsNotTeam(member)) {
                return false;
            }
        }
        return true;
    }

    public SlashCommandEvent getEvent() {
        return event;
    }

    public void setEvent(SlashCommandEvent event) {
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
}
