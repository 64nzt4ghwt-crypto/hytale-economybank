package com.howlstudio.economybank;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.concurrent.*;
public class BankManager {
    private final Path dataDir;
    private final Map<UUID,BankAccount> accounts=new HashMap<>();
    private static final double DAILY_INTEREST=0.005; // 0.5%
    private ScheduledExecutorService scheduler;
    public BankManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getAccountCount(){return accounts.size();}
    public BankAccount getOrCreate(UUID uid,String name){return accounts.computeIfAbsent(uid,k->{BankAccount a=new BankAccount(k,name);save();return a;});}
    public void startInterest(){scheduler=Executors.newSingleThreadScheduledExecutor();scheduler.scheduleAtFixedRate(()->{for(BankAccount a:accounts.values())a.applyInterest(DAILY_INTEREST);save();System.out.println("[Bank] Interest applied to "+accounts.size()+" accounts.");},24,24,TimeUnit.HOURS);}
    public void stopInterest(){if(scheduler!=null)scheduler.shutdownNow();}
    public void save(){try{StringBuilder sb=new StringBuilder();for(BankAccount a:accounts.values())sb.append(a.toConfig()).append("\n");Files.writeString(dataDir.resolve("accounts.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("accounts.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){BankAccount a=BankAccount.fromConfig(l);if(a!=null)accounts.put(a.getUuid(),a);}}catch(Exception e){}}
    public AbstractPlayerCommand getBankCommand(){
        return new AbstractPlayerCommand("bank","Bank vault. /bank balance|deposit <n>|withdraw <n>|transfer <player> <n>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                BankAccount acc=getOrCreate(playerRef.getUuid(),playerRef.getUsername());
                String[]args=ctx.getInputString().trim().split("\\s+",3);
                String sub=args.length>0?args[0].toLowerCase():"balance";
                switch(sub){
                    case"balance","bal"->{playerRef.sendMessage(Message.raw("[Bank] Balance: §6"+String.format("%.2f",acc.getBalance())+" coins§r (0.5% daily interest)"));}
                    case"deposit"->{if(args.length<2)break;try{double amt=Double.parseDouble(args[1]);if(acc.deposit(amt)){save();playerRef.sendMessage(Message.raw("[Bank] Deposited §6"+String.format("%.2f",amt)+"§r. New balance: "+String.format("%.2f",acc.getBalance())));}else{playerRef.sendMessage(Message.raw("[Bank] Invalid amount."));}}catch(Exception e){playerRef.sendMessage(Message.raw("Usage: /bank deposit <amount>"));}}
                    case"withdraw"->{if(args.length<2)break;try{double amt=Double.parseDouble(args[1]);if(acc.withdraw(amt)){save();playerRef.sendMessage(Message.raw("[Bank] Withdrew §6"+String.format("%.2f",amt)+"§r. Balance: "+String.format("%.2f",acc.getBalance())));}else{playerRef.sendMessage(Message.raw("[Bank] Insufficient funds. Balance: "+String.format("%.2f",acc.getBalance())));}}catch(Exception e){playerRef.sendMessage(Message.raw("Usage: /bank withdraw <amount>"));}}
                    case"transfer"->{if(args.length<3)break;
                        PlayerRef target=null;for(PlayerRef p:Universe.get().getPlayers())if(p.getUsername().equalsIgnoreCase(args[1])){target=p;break;}
                        if(target==null){playerRef.sendMessage(Message.raw("[Bank] Player not online."));break;}
                        try{double amt=Double.parseDouble(args[2]);BankAccount toAcc=getOrCreate(target.getUuid(),target.getUsername());
                            if(acc.withdraw(amt)){toAcc.deposit(amt);save();playerRef.sendMessage(Message.raw("[Bank] Transferred §6"+String.format("%.2f",amt)+"§r to "+target.getUsername()));target.sendMessage(Message.raw("[Bank] Received §6"+String.format("%.2f",amt)+"§r from "+playerRef.getUsername()));}
                            else{playerRef.sendMessage(Message.raw("[Bank] Insufficient funds."));}}catch(Exception e){playerRef.sendMessage(Message.raw("Usage: /bank transfer <player> <amount>"));}}
                    default->playerRef.sendMessage(Message.raw("Usage: /bank balance | deposit <n> | withdraw <n> | transfer <player> <n>"));
                }
            }
        };
    }
}
