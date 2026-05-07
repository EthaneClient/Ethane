package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import net.minecraft.class_7439;

public class AutoGGModule extends Module {
   private static final String[] REGEX = new String[] {
      "^ +1st Killer - ?\\[?\\w*\\+*\\]? \\w+ - \\d+(?: Kills?)?$",
      "^ *1st (?:Place ?)?(?:-|:)? ?\\[?\\w*\\+*\\]? \\w+(?: : \\d+| - \\d+(?: Points?)?| - \\d+(?: x .)?| \\(\\w+ .{1,6}\\) - \\d+ Kills?|: \\d+:\\d+| - \\d+ (?:Zombie )?(?:Kills?|Blocks? Destroyed)| - \\[LINK\\])?$",
      "^ +Winn(?:er #1 \\(\\d+ Kills\\): \\w+ \\(\\w+\\)|er(?::| - )(?:Hiders|Seekers|Defenders|Attackers|PLAYERS?|MURDERERS?|Red|Blue|RED|BLU|\\w+)(?: Team)?|ers?: ?\\[?\\w*\\+*\\]? \\w+(?:, ?\\[?\\w*\\+*\\]? \\w+)?|ing Team ?[\\:-] (?:Animals|Hunters|Red|Green|Blue|Yellow|RED|BLU|Survivors|Vampires))$",
      "^ +Alpha Infected: \\w+ \\(\\d+ infections?\\)$",
      "^ +Murderer: \\w+ \\(\\d+ Kills?\\)$",
      "^ +You survived \\d+ rounds!$",
      "^ +(?:UHC|SkyWars|Bridge|Sumo|Classic|OP|MegaWalls|Bow|NoDebuff|Blitz|Combo|Bow Spleef) (?:Duel|Doubles|3v3|4v4|Teams|Deathmatch|2v2v2v2|3v3v3v3)? ?- \\d+:\\d+$",
      "^ +They captured all wools!$",
      "^ +Game over!$",
      "^ +[\\d\\.]+k?/[\\d\\.]+k? \\w+$",
      "^ +(?:Criminal|Cop)s won the game!$",
      "^ +\\[?\\w*\\+*\\]? \\w+ - \\d+ Final Kills$",
      "^ +Zombies - \\d*:?\\d+:\\d+ \\(Round \\d+\\)$",
      "^ +. YOUR STATISTICS .$",
      "^ {36}Winner(s?)$",
      "^ {21}Bridge CTF [a-zA-Z]+ - \\d\\d:\\d\\d$"
   };

   public AutoGGModule() {
      super("Auto GG", "Automatically says GG after a game.", ModuleCategory.PLAYER);
   }

   @Subscribe
   private void onPacketReceive(ReceivePacketEvent event) {
      if (this.mc.field_1724 == null) return;

      if (event.getPacket() instanceof class_7439) { // GameMessageS2CPacket
         class_7439 packet = (class_7439) event.getPacket();
         String content = packet.field_39106().getString(); // content.getString()
         
         for (String regex : REGEX) {
            if (content.matches(regex)) {
               this.mc.method_1562().method_45729("gg"); // sendChatMessage
               break;
            }
         }
      }
   }
}
