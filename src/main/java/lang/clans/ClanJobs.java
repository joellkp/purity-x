package lang.clans;

public enum ClanJobs {

    DEFAULT("Hinweis 134", "-", "Hinweis 134", 0, 0.0, 0, 0, 0, 0),
    LEVEL_1("Hinweis 135", "-", "Hinweis 136", 300, 5500.0, 0, 5, 0, 0),
    LEVEL_2("Hinweis 137", "-", "Beschreibung", 480, 25000.0, 50, 1, 1, 0),
    LEVEL_3("Hinweis 138", "-", "Beschreibung", 600, 75000.0, 50, 3, 2, 0),
    LEVEL_4("Hinweis 139", "-", "Beschreibung", 4320, 115000.0, 450, 5, 0, 0),
    LEVEL_5("Hinweis 140", "-", "Beschreibung", 1320, 250000.0, 50, 0, 3, 1),
    LEVEL_6("Hinweis 141", "-", "Beschreibung", 7200, 750000.0, 100, 0, 0, 2),
    LEVEL_7("Hinweis 142", "-", "Beschreibung", 2880, 1200000.0, 0, 10, 2, 0),
    LEVEL_8("Hinweis 143", "-", "Beschreibung", 14400, 2000000.0, 1000, 0, 0, 1),
    LEVEL_9("Hinweis 144", "-", "Beschreibung", 20160, 5000000.0, 500, 20, 5, 1),
    LEVEL_10("Hinweis 145", "-", "Beschreibung", 14400, 12000000.0, 500, 5, 2, 5);

    private final String name;
    private final String emote;
    private final String description;
    private final int duration; // in minutes
    private final Double requiredXp;
    private final int moneyAmount;
    private final int junkAmount;
    private final int metalAmount;
    private final int jewelryAmount;

    ClanJobs(final String name, final String emote, final String description, final int duration, final Double requiredXp, final int moneyAmount, final int junkAmount, final int metalAmount, final int jewelryAmount) {
        this.name = name;
        this.emote = emote;
        this.description = description;
        this.duration = duration;
        this.requiredXp = requiredXp;
        this.moneyAmount = moneyAmount;
        this.junkAmount = junkAmount;
        this.metalAmount = metalAmount;
        this.jewelryAmount = jewelryAmount;
    }

    public String getName() {
        return name;
    }

    public String getEmote() {
        return emote;
    }

    public String getDescription() {
        return description;
    }

    public int getDuration() {
        return duration;
    }

    public Double getRequiredXp() {
        return requiredXp;
    }

    public int getMoneyAmount() {
        return moneyAmount;
    }

    public int getJunkAmount() {
        return junkAmount;
    }

    public int getMetalAmount() {
        return metalAmount;
    }

    public int getJewelryAmount() {
        return jewelryAmount;
    }
}
