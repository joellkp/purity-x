package lang.executable.command;

import io.messenger.Messages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.executable.Executable.Permissions;
import lang.executable.command.admin_commands.*;
import lang.executable.command.clan_commands.*;
import lang.executable.command.info_commands.*;
import lang.executable.command.moderation_commands.*;
import lang.executable.command.user_commands.*;
import lang.executable.command.voice_commands.*;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommandHandler {

    public static List<CommandFactory> commandList = new ArrayList<>();
    public static Map<String, CommandFactory> commandMap = new ConcurrentHashMap<>();

    static {
        commandList.add(new PermissionShowCommand());
        commandList.add(new BalanceShowCommand());
        commandList.add(new CheckInCommand());
        commandList.add(new XpShowCommand());
        commandList.add(new PermissionGiveCommand());
        commandList.add(new ReloadCommand());
        commandList.add(new RepostWithButtonsCommand());
        commandList.add(new KickCommand());
        commandList.add(new BanCommand());
        commandList.add(new UnbanCommand());
        commandList.add(new BadReputationCommand());
        commandList.add(new MuteCommand());
        commandList.add(new JailCommand());
        commandList.add(new ClearMessagesCommand());
        commandList.add(new AnnounceCommand());
        commandList.add(new PayCommand());
        commandList.add(new AddMoneyCommand());
        commandList.add(new GiveBoostRewardsCommand());
        commandList.add(new UseItemCommand());
        commandList.add(new AddItemCommand());
        commandList.add(new RemoveItemCommand());
        commandList.add(new InventoryShowCommand());
        commandList.add(new SetBirthdayCommand());
        commandList.add(new UserInfoCommand());
        commandList.add(new SellCommand());
        commandList.add(new CooldownsShowCommand());
        commandList.add(new ShopCommand());
        commandList.add(new BuyCommand());
        commandList.add(new ProposeCommand());
        commandList.add(new RateShowCommand());
        commandList.add(new DivorceCommand());
        commandList.add(new VoiceMuteCommand());
        commandList.add(new VoiceLockCommand());
        commandList.add(new VoiceUserLimitCommand());
        commandList.add(new VoiceKickCommand());
        commandList.add(new VoicePermitCommand());
        commandList.add(new VoiceDenyCommand());
        commandList.add(new ChangeXpMultiplierCommand());
        commandList.add(new CloseTicketCommand());
        commandList.add(new ClanSetRoleColorCommand());
        commandList.add(new ClanInviteCommand());
        commandList.add(new ClanPromoteCommand());
        commandList.add(new ClanDemoteCommand());
        commandList.add(new ClanDeleteCommand());
        commandList.add(new ClanKickCommand());
        commandList.add(new ClanLeaveCommand());
        commandList.add(new ClanJobCommand());
        commandList.add(new ClanWorkCommand());
        commandList.add(new ClanInfoCommand());
        commandList.add(new RedeemCommand());
        commandList.add(new IdCommand());
        commandList.add(new IdShowCommand());
        commandList.add(new GiveawayCommand());
        commandList.add(new PollCommand());
        commandList.add(new PingCommand());
        commandList.add(new ClanDisplayCommand());
        commandList.add(new ChatTopicCommand());
        commandList.add(new LeaderboardCommand());
        commandList.add(new DeadchatCommand());
        commandList.add(new SayCommand());
    }

    public static void updateCommandList() {
        CommandListUpdateAction update = PurityBot.jda.updateCommands();
        for (CommandFactory factory : commandList) {
            CommandProperties properties = factory.getClass().getAnnotation(CommandProperties.class);
            for (String name : properties.names()) {
                commandMap.put(name, factory);
                update.addCommands(buildCommand(name, properties));
            }
        }
        update.queue();
    }

    static SlashCommandData buildCommand(String name, CommandProperties properties) {
        SlashCommandData command = Commands.slash(name, properties.description());
        OptionType[] types = properties.optionType();
        String[] names = properties.optionName();
        String[] descriptions = properties.optionDesc();
        boolean[] required = properties.optionRequired();
        String[] ranges = properties.optionRange();
        String[] choices = properties.optionChoices();
        boolean[] autocomplete = properties.optionAutocomplete();

        for (int index = 0; index < types.length; index++) {
            OptionData option = new OptionData(types[index], names[index], descriptions[index], required[index]);
            if (index < ranges.length) {
                applyRange(option, ranges[index]);
            }
            if (index < autocomplete.length && autocomplete[index]) {
                option.setAutoComplete(true);
            }
            if (index < choices.length) {
                applyChoices(option, choices[index]);
            }
            command.addOptions(option);
        }
        return command;
    }

    private static void applyRange(OptionData option, String range) {
        int comma = range.indexOf(',');
        if (comma < 0) {
            return;
        }
        String minimum = range.substring(0, comma);
        String maximum = range.substring(comma + 1);
        if (minimum.isEmpty()) {
            option.setMaxValue(Double.parseDouble(maximum));
        } else if (maximum.isEmpty()) {
            option.setMinValue(Double.parseDouble(minimum));
        } else {
            option.setRequiredRange(Double.parseDouble(minimum), Double.parseDouble(maximum));
        }
    }

    private static void applyChoices(OptionData option, String choices) {
        if (!choices.contains(",")) {
            return;
        }
        for (String choice : choices.split(", ")) {
            if (choice.startsWith("D_")) {
                option.addChoice(choice, Double.parseDouble(choice.substring(2)));
            } else if (choice.startsWith("L_")) {
                option.addChoice(choice, Long.parseLong(choice.substring(2)));
            } else {
                option.addChoice(choice, choice);
            }
        }
    }

    public static void handleAutocompleteInteraction(CommandAutoCompleteInteractionEvent event) {
        var guild = event.getGuild();
        var server = guild == null ? null : Server.servers.get(guild.getIdLong());
        var member = server == null ? null : server.commandMember(event.getUser().getIdLong(), guild.getOwnerIdLong());
        var factory = commandMap.get(event.getName());
        if (factory instanceof Command.AutoComplete command && member != null
                && member.hasCommandPermission(guild.getOwnerIdLong(), commandPermissions(factory))) {
            command.autocomplete(event, member, server);
        } else {
            event.replyChoices(List.of()).queue();
        }
    }

    public static synchronized void handleSlashCommand(SlashCommandInteractionEvent event) {
        var guild = event.getGuild();
        var server = guild == null ? null : Server.servers.get(guild.getIdLong());
        var member = server == null ? null : server.commandMember(event.getUser().getIdLong(), guild.getOwnerIdLong());
        var factory = commandMap.get(event.getName());
        if (factory == null || member == null
                || !member.hasCommandPermission(guild.getOwnerIdLong(), commandPermissions(factory))) {
            event.reply(Messages.Errors.INSUFFICIENT_PERMISSIONS.getMessage()).setEphemeral(true).queue();
            return;
        }
        Command command = factory.newInstance(event);
        if (!command.isEligible()) {
            Messenger.respond(command);
            return;
        }
        if (command.use()) {
            PurityBot.stats.addAmountUsedCommands(1);
        }
    }

    private static Permissions[] commandPermissions(CommandFactory factory) {
        return factory.getClass().getAnnotation(CommandProperties.class).permissions();
    }
}
