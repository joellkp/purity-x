package lang;

import io.db.DataManager;
import io.listeners.*;
import lang.executable.command.CommandHandler;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.ItemHandler;
import lang.executable.item.items.functional_items.Lootbox;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.MemberCachePolicy;

import javax.security.auth.login.LoginException;
import java.util.EnumSet;

public class PurityBot {

    public static JDA jda;
    public static GuildMaintenance timer = new GuildMaintenance();
    public static Thread timerThread = null;

    public static void main(String[] args)
    {
        ItemHandler.updateItemList();
        Lootbox.initializeItemTreeMap();
        try
        {
            jda = JDABuilder.create(args[0], EnumSet.allOf(GatewayIntent.class))
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .addEventListeners(
                            new NameChangeListener(),
                            new NewUserListener(),
                            new MessageListener(),
                            new SlashCommandListener(),
                            new VoiceActionListener(),
                            new ButtonClickListener(),
                            new SelectionMenuListener(),
                            new BoosterListener(),
                            new ReactionsListener())
                    .build();
            jda.awaitReady();
        }
        catch (InterruptedException | LoginException e)
        {
            e.printStackTrace();
        }
        loadData();
        timerThread = new Thread(timer);
        timerThread.start();
        CommandHandler.updateCommandList();
    }

    private synchronized static void loadData() {
        for(Guild g : jda.getGuilds()) {
            try {
                Server server = DataManager.loadServer(g.getIdLong());
                for(Member member : g.loadMembers().get()) {
                    if(!server.getUsers().containsKey(member.getIdLong())) {
                        User user = new User(member.getIdLong());
                        server.getUsers().put(member.getIdLong(), user);
                    } else {
                        User user = server.getUsers().get(member.getIdLong());
                        if(member.getVoiceState().inVoiceChannel()) {
                            user.getCooldowns().put(CooldownType.VOICE_XP, new Cooldown(CooldownType.VOICE_XP));
                        } else {
                            user.getCooldowns().remove(CooldownType.VOICE_XP);
                        }
                        if(user.isBanned()) {
                            user.setBanned(false);
                        }
                    }
                }
                server.initialize();
                Server.servers.put(g.getIdLong(), server);
            } catch (Exception e) {
                e.printStackTrace();

                Server server = new Server(g.getIdLong());
                DataManager.storeServer(server);
                for(Member member : g.loadMembers().get()) {
                    if(!server.getUsers().containsKey(member.getIdLong())) {
                        User user = new User(member.getIdLong());
                        server.getUsers().put(member.getIdLong(), user);
                    }
                }
                server.initialize();
                Server.servers.put(g.getIdLong(), server);
            }
        }
        DataManager.loadMessages();
    }
}
