package com.smartstreamlabs.deepfreeze.qa;
import java.nio.file.*;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
public final class IceNoiseQa{
 public static void verify()throws Exception{
  var noise=NormalNoise.createParity(-4,1.0,0.0,1.0).create(new com.smartstreamlabs.deepfreeze.worldgen.GradientRandomSource(new XoroshiroRandomSource(1234)));int count=0;double max=0;var samples=new StringBuilder("x,y,z,expected,actual,delta\n");
  var stream=IceNoiseQa.class.getResourceAsStream("/expected/ice-noise-26.4.csv");if(stream==null)throw new AssertionError("Missing independently probed noise samples");
  for(String line:new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).split("\\R"))if(line.startsWith("NOISE_CSV,")){
   String[] fields=line.split(",");float expected=Float.parseFloat(fields[4]),actual=(float)noise.get(Integer.parseInt(fields[1]),Integer.parseInt(fields[2]),Integer.parseInt(fields[3]));
   max=Math.max(max,Math.abs((double)expected-actual));samples.append(fields[1]).append(',').append(fields[2]).append(',').append(fields[3]).append(',').append(expected).append(',').append(actual).append(',').append((double)actual-expected).append('\n');count++;
  }
  Files.writeString(Path.of("port263-noise-measurements.csv"),samples);
  if(count!=100||max>0.000002)throw new AssertionError("Native noise comparison failed: count="+count+" max="+max);
  String result="PASS native final-26.4 versus 26.3 gradient samples="+count+" maximum_absolute_difference="+max+"\n";
  stream.close();Files.writeString(Path.of("phase3-noise-adapter.txt"),result);System.out.print(result);
 }
}
