package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.worldgen.IceCaveClimate;
import net.minecraft.world.level.biome.Climate;
import java.nio.file.*;
import java.util.List;

/** Compare 1.20.1 climate serialization to the separately probed native 26.4 cell. */
public final class IceClimateQa {
    public static void main(String[] args) throws Exception {
        JsonObject facts=JsonParser.parseString(Files.readString(Path.of("research/phase3/verified-facts.json"))).getAsJsonObject().getAsJsonObject("climate_quantized");
        var cell=IceCaveClimate.referencePoint();
        List<Climate.Parameter> actual=List.of(cell.temperature(),cell.humidity(),cell.continentalness(),cell.erosion(),cell.depth(),cell.weirdness());
        String[] axes={"temperature","humidity","continentalness","erosion","depth","weirdness"};
        for(int i=0;i<axes.length;i++){
            JsonArray expected=facts.getAsJsonArray(axes[i]);
            if(actual.get(i).min()!=expected.get(0).getAsLong()||actual.get(i).max()!=expected.get(1).getAsLong())throw new AssertionError("Cross-version quantization mismatch: "+axes[i]);
        }
        if(cell.offset()!=facts.get("offset").getAsLong())throw new AssertionError("Offset mismatch");
        String result="PASS six climate axes and offset match independently probed final 26.4. This does not test biome registration, natural generation, rarity or seed parity.\n";
        Files.createDirectories(Path.of("qa/phase3"));Files.writeString(Path.of("qa/phase3/climate-adapter.txt"),result);System.out.print(result);
    }
    private IceClimateQa() {}
}
