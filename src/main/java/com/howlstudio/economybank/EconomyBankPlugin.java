package com.howlstudio.economybank;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** EconomyBank — Bank vault for players to store currency. Interest, deposits, withdrawals, transfers. */
public final class EconomyBankPlugin extends JavaPlugin {
    private BankManager bank;
    public EconomyBankPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[Bank] Loading...");
        bank=new BankManager(getDataDirectory());
        new BankListener(bank).register();
        CommandManager.get().register(bank.getBankCommand());
        bank.startInterest();
        System.out.println("[Bank] Ready. "+bank.getAccountCount()+" accounts.");
    }
    @Override protected void shutdown(){if(bank!=null){bank.stopInterest();bank.save();}System.out.println("[Bank] Stopped.");}
}
