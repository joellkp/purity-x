package lang.executable.item;

import constants.Constants;
import lang.Server;
import lang.executable.item.items.valuable_items.Junk;
import util.MathUtil;

import java.util.Random;

public class RateManager {

    private Server server;
    private double junkRate = Constants.DEFAULT_JUNK_RATE;
    private double metalRate = Constants.DEFAULT_METAL_RATE;
    private double jewelryRate = Constants.DEFAULT_JEWELRY_RATE;
    private final Random random = new Random();

    public RateManager(Server server) {
        this.server = server;
    }

    public void changeRateValues() {
        junkRate = getRandomRate(junkRate, Constants.MAXIMUM_JUNK_RATE, Constants.MINIMUM_JUNK_RATE);
        metalRate = getRandomRate(metalRate, Constants.MAXIMUM_METAL_RATE, Constants.MINIMUM_METAL_RATE);
        jewelryRate = getRandomRate(jewelryRate, Constants.MAXIMUM_JEWELRY_RATE, Constants.MINIMUM_JEWELRY_RATE);
    }

    public double getRandomRate(double currentRate, double maximumRate, double minimumRate) {
        int s = random.nextBoolean() ? 1 : -1;
        double change = getChange(currentRate, s == 1 ? maximumRate : minimumRate);

        return currentRate + (s * change);
    }

    public Double getChange(double currentRate, double limit) {
        double difference = MathUtil.round2(Math.abs(currentRate - limit));
        return Constants.RATE_CHANGE_PERCENTILE * MathUtil.round2(Math.random()) * difference;
    }

    public static void changeServerRates() {
        for(var entry : Server.servers.entrySet()) {
            entry.getValue().getRateManager().changeRateValues();
        }
    }

    public void changeRate(Item item, int amount, boolean sold) {
        double am = amount;
        switch (item.getClass().getSimpleName()) {
            case "Junk" -> {
                if (sold) {
                    junkRate += (am / (double) server.getTotalJunkAmount()) * Math.abs((Constants.MAXIMUM_JUNK_RATE - junkRate));
                    server.setTotalJunkAmount(server.getTotalJunkAmount() - amount);
                } else {
                    server.setTotalJunkAmount(server.getTotalJunkAmount() + amount);
                    junkRate -= (am / (double) server.getTotalJunkAmount()) * Math.abs((junkRate - Constants.MINIMUM_JUNK_RATE));
                }
                junkRate = MathUtil.round2(junkRate);
            }
            case "Metal" -> {
                if(sold) {
                    metalRate += (am / (double) server.getTotalMetalAmount()) * Math.abs((Constants.MAXIMUM_METAL_RATE - metalRate));
                    server.setTotalMetalAmount(server.getTotalMetalAmount() - amount);
                } else {
                    server.setTotalMetalAmount(server.getTotalMetalAmount() + amount);
                    metalRate -= (am / (double) server.getTotalMetalAmount()) * Math.abs((metalRate - Constants.MINIMUM_METAL_RATE));
                }
                metalRate = MathUtil.round2(metalRate);
            }
            case "Jewelry" -> {
                if(sold) {
                    jewelryRate += (am / (double) server.getTotalJewelryAmount()) * Math.abs((Constants.MAXIMUM_JEWELRY_RATE - jewelryRate));
                    server.setTotalJewelryAmount(server.getTotalJewelryAmount() - amount);
                } else {
                    server.setTotalJewelryAmount(server.getTotalJewelryAmount() + amount);
                    jewelryRate -= (am / (double) server.getTotalJewelryAmount()) * Math.abs((jewelryRate - Constants.MINIMUM_JEWELRY_RATE));
                }
                jewelryRate = MathUtil.round2(jewelryRate);
            }
        }
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public double getJunkRate() {
        return junkRate;
    }

    public void setJunkRate(double junkRate) {
        this.junkRate = junkRate;
    }

    public double getMetalRate() {
        return metalRate;
    }

    public void setMetalRate(double metalRate) {
        this.metalRate = metalRate;
    }

    public double getJewelryRate() {
        return jewelryRate;
    }

    public void setJewelryRate(double jewelryRate) {
        this.jewelryRate = jewelryRate;
    }
}
