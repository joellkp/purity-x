# Purity-X

I built Purity-X for a private German-speaking Discord community and ran it on a Raspberry Pi 4. Members gained experience in chat, earned currency from daily check-ins and traded items at changing prices. Each member had a personal inventory. They could also form clans, take on jobs and claim rewards during community events.

Alongside the game, Purity-X handled everyday server tasks. Members could open temporary voice channels and manage who joined them. Moderators could filter media in designated channels, manage permissions and issue kicks and bans. Polls and giveaways ran through the same Discord interface.

The bot uses Java and JDA (Java Discord API). Listeners handle messages, slash commands, button clicks and reactions. Command and item factories supply the matching action, from transferring currency to opening a loot box. Each Discord server has its own balances, inventories and clan records, which Gson saves to JSON between sessions.

Active development has ended. The Maven build and tests passed offline on JDK 17. Live operation on Discord and the Pi has not been revalidated.
