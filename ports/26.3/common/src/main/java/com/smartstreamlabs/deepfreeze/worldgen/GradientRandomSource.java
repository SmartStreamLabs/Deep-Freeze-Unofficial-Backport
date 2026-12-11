package com.smartstreamlabs.deepfreeze.worldgen;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.*;
/** Preserve the verified 53-bit double draws used by this mod's ice gradient.
 * NeoForge 26.1.0.19-beta rounds these draws through float in both verified runtime artifacts.
 * All other draws, seeds and permutations remain native. No sample-time wrapper. */
public final class GradientRandomSource implements RandomSource {
 private final RandomSource delegate;
 public GradientRandomSource(RandomSource delegate){this.delegate=delegate;}
 public RandomSource fork(){return new GradientRandomSource(delegate.fork());}
 public PositionalRandomFactory forkPositional(){return new Factory(delegate.forkPositional());}
 public void setSeed(long seed){delegate.setSeed(seed);}
 public int nextInt(){return delegate.nextInt();}
 public int nextInt(int bound){return delegate.nextInt(bound);}
 public long nextLong(){return delegate.nextLong();}
 public boolean nextBoolean(){return delegate.nextBoolean();}
 public float nextFloat(){return delegate.nextFloat();}
 public double nextDouble(){
  if(delegate instanceof XoroshiroRandomSource)return (delegate.nextLong()>>>11)*0x1.0p-53;
  if(delegate instanceof BitRandomSource bits)return (((long)bits.next(26)<<27)|bits.next(27))*0x1.0p-53;
  return delegate.nextDouble();
 }
 public double nextGaussian(){return delegate.nextGaussian();}
 public void consumeCount(int count){delegate.consumeCount(count);}
 private record Factory(PositionalRandomFactory delegate) implements PositionalRandomFactory {
  public RandomSource fromHashOf(String key){return new GradientRandomSource(delegate.fromHashOf(key));}
  public RandomSource fromSeed(long seed){return new GradientRandomSource(delegate.fromSeed(seed));}
  public RandomSource at(int x,int y,int z){return new GradientRandomSource(delegate.at(x,y,z));}
  public void parityConfigString(StringBuilder builder){delegate.parityConfigString(builder);}
 }
}
