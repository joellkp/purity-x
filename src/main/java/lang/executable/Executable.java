package lang.executable;

import lang.time.Session;
import net.dv8tion.jda.api.EmbedBuilder;

public abstract class Executable {

    protected transient Session session;
    protected transient EmbedBuilder response;

    public Executable() {
        response = new EmbedBuilder();
    }

    public abstract boolean isEligible();

    public abstract boolean use();

    public boolean state_0() {
        return false;
    }

    public boolean state_1() {
        return false;
    }

    public boolean state_2() {
        return false;
    }

    public boolean state_3() {
        return false;
    }

    public boolean state_4() {
        return false;
    }

    public boolean state_5() {
        return false;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public enum Permissions {
        JAILED,
        USER,
        USERPLUS,
        ANALYST,
        CHATSUPPORTER,
        MODERATOR,
        TEAM,
        ADMIN,
        OWNER,
        BOOSTER,
        TESTER
    }
}
