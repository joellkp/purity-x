package lang.executable.command;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.admin_commands.*;
import lang.executable.command.clan_commands.*;
import lang.executable.command.info_commands.*;
import lang.executable.command.moderation_commands.*;
import lang.executable.command.user_commands.*;
import lang.executable.command.voice_commands.*;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;
import net.dv8tion.jda.internal.interactions.CommandDataImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommandHandler {

    public static List<CommandFactory> commandList = new ArrayList<>();
    public static Map<String, CommandFactory> commandMap = new ConcurrentHashMap<>();
    public static CommandListUpdateAction commandUpdater;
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

        commandUpdater = PurityBot.jda.updateCommands();

        for(CommandFactory commandFactory : commandList) {
            for(String name : commandFactory.getClass().getAnnotation(CommandProperties.class).names()) {

                commandMap.put(name, commandFactory);

                CommandDataImpl commandData = new CommandDataImpl(name, commandFactory.getClass().getAnnotation(CommandProperties.class).description());
                OptionType[] optionTypes = commandFactory.getClass().getAnnotation(CommandProperties.class).optionType();

                if(optionTypes.length >= 1) {

                    String[] optionName = commandFactory.getClass().getAnnotation(CommandProperties.class).optionName();
                    String[] optionDesc = commandFactory.getClass().getAnnotation(CommandProperties.class).optionDesc();
                    boolean[] optionRequired = commandFactory.getClass().getAnnotation(CommandProperties.class).optionRequired();
                    String[] optionRange = commandFactory.getClass().getAnnotation(CommandProperties.class).optionRange();
                    String[] optionChoices = commandFactory.getClass().getAnnotation(CommandProperties.class).optionChoices();
                    boolean[] optionAutocomplete = commandFactory.getClass().getAnnotation(CommandProperties.class).optionAutocomplete();

                    for(int i = 0; i < optionTypes.length; i++) {
                        OptionData data = new OptionData(optionTypes[i], optionName[i], optionDesc[i]).setRequired(optionRequired[i]);
                        if(!(optionRange.length == 1 && optionRange[0].equals("")) && !optionRange[i].isBlank() && !optionRange[i].isEmpty() && optionRange[i].contains(",")) {

                            String[] range = optionRange[i].split(",");
                            if(range.length == 2) {
                                if(optionRange[i].startsWith(",")) { data.setMaxValue(Double.parseDouble(range[1])); }
                                else { data.setRequiredRange(Double.parseDouble(range[0]), Double.parseDouble(range[1])); }
                            } else {
                                data.setMinValue(Double.parseDouble(range[0]));
                            }
                        }

                        if(!(optionAutocomplete.length == 1 && !optionAutocomplete[0])) {
                            data.setAutoComplete(optionAutocomplete[i]);
                        }

                        if(!(optionChoices.length == 1 && optionChoices[0].equals("")) && !optionChoices[i].isEmpty() && !optionChoices[i].isBlank() && optionChoices[i].contains(",")) {
                            for(String choice : optionChoices[i].split(", ")) {
                                if(choice.startsWith("D_")) {
                                    data.addChoice(choice, Double.parseDouble(choice.split("_")[1]));
                                } else if(choice.startsWith("L_")) {
                                    data.addChoice(choice, Long.parseLong(choice.split("_")[1]));
                                } else {
                                    data.addChoice(choice, choice);
                                }
                            }
                        }

                        commandData.addOptions(data);
                    }
                }
                commandUpdater.addCommands(commandData);
            }
        }
        commandUpdater.queue();
    }

    public static void handleAutocompleteInteraction(CommandAutoCompleteInteractionEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        Command.AutoComplete command = (Command.AutoComplete) commandMap.get(event.getName());
        command.autocomplete(event, user, server);
    }

    public static synchronized void handleSlashCommand(SlashCommandInteractionEvent event) {
        long serverId = event.getGuild().getIdLong();
        long userId = event.getUser().getIdLong();
        String commandName = event.getName();

        if(isPermissionGranted(serverId, userId, commandName)) {
            Command command = commandMap.get(commandName).newInstance(event);
            if(command.isEligible()) {
                command.use();
                PurityBot.stats.addAmountUsedCommands(1);
            }
            else { Messenger.respond(command); }
        } else {
            Messenger.respond(event, EmbedFactory.errorResponse(commandMap.get(commandName).newInstance(event), Messages.Errors.INSUFFICIENT_PERMISSIONS), true);
        }
    }

    public static boolean isPermissionGranted(long serverId, long userId, String commandName) {
        List<Executable.Permissions> userPermissions = Server.servers.get(serverId).getUsers().get(userId).getPermissions();
        List<Executable.Permissions> requiredPermissions = Arrays.asList(commandMap.get(commandName).getClass().getAnnotation(CommandProperties.class).permissions());

        if(userPermissions.contains(Executable.Permissions.OWNER)) { return true; }
        else { return userPermissions.stream().anyMatch(requiredPermissions::contains); }
    }
}
