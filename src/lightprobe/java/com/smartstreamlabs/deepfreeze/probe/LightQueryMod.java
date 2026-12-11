package com.smartstreamlabs.deepfreeze.probe;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;

/** Local test observer only. Read-only, no registries, ticks or game changes. */
@Mod("df_light_probe")
public final class LightQueryMod {
 public LightQueryMod(){MinecraftForge.EVENT_BUS.addListener(this::commands);new ServerMeasurements();new NamespaceProbe();new CopperSaveProbe();new ForwardStateProbe();}
 private void commands(RegisterCommandsEvent event){
  event.getDispatcher().register(Commands.literal("df_light").requires(s->s.hasPermission(4)).then(Commands.argument("pos",BlockPosArgument.blockPos()).executes(c->{
   var pos=BlockPosArgument.getLoadedBlockPos(c,"pos");var level=c.getSource().getLevel();int block=level.getBrightness(LightLayer.BLOCK,pos),sky=level.getBrightness(LightLayer.SKY,pos);
   String text="LIGHT {\"pos\":["+pos.getX()+","+pos.getY()+","+pos.getZ()+"],\"block_light\":"+block+",\"sky_light\":"+sky+"}";
   c.getSource().sendSuccess(()->Component.literal(text),false);return block;
  })));
 }
}
