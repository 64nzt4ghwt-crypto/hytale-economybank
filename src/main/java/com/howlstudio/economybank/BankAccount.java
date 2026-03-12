package com.howlstudio.economybank;
import java.util.UUID;
public class BankAccount {
    private final UUID uuid;
    private String name;
    private double balance;
    public BankAccount(UUID uuid,String name){this.uuid=uuid;this.name=name;this.balance=0;}
    public UUID getUuid(){return uuid;} public String getName(){return name;} public void setName(String n){name=n;}
    public double getBalance(){return balance;}
    public boolean deposit(double amount){if(amount<=0)return false;balance+=amount;return true;}
    public boolean withdraw(double amount){if(amount<=0||amount>balance)return false;balance-=amount;return true;}
    public void applyInterest(double rate){balance+=balance*rate;}
    public String toConfig(){return uuid+"|"+name+"|"+String.format("%.2f",balance);}
    public static BankAccount fromConfig(String s){String[]p=s.split("\\|",3);if(p.length<3)return null;BankAccount a=new BankAccount(UUID.fromString(p[0]),p[1]);a.balance=Double.parseDouble(p[2]);return a;}
}
