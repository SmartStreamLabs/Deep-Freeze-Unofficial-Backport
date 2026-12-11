package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import com.smartstreamlabs.deepfreeze.forge.ForgeBlocks;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Uses actual loaded server recipes, actual BlockItem placement and survival destruction. */
@GameTestHolder(DecorativeBlocks.MOD_ID)
public final class ParityTests {
    static int assertions;
    static void check(boolean ok, String message) {
        assertions++;
        if (!ok) throw new GameTestAssertException(message);
    }
    static ResourceLocation id(String path) { return path.startsWith("recipes/")?DeepFreezeBackport.id(path):net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft",path); }
    static Item item(String name) { return BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(remap(name))); }
    static String remap(String name) {
        String path = name.split(":")[1];
        return ForgeBlocks.BLOCKS_BY_ID.containsKey(path) ? "minecraft:" + path : name;
    }
    static Reader resource(String path) {
        InputStream input = ParityTests.class.getResourceAsStream(path);
        if (input == null) throw new IllegalStateException("Missing QA fixture " + path);
        return new InputStreamReader(input, StandardCharsets.UTF_8);
    }
    static JsonArray recipes() {
        try (Reader reader = resource("/expected/decorative-recipes.json")) { return JsonParser.parseReader(reader).getAsJsonArray(); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
    static Map<String,String[]> properties() {
        Map<String,String[]> rows = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(resource("/expected/reference-properties.csv"))) {
            reader.lines().skip(1).forEach(line -> {String[] fields = line.split(","); rows.put(fields[0], fields);});
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return rows;
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        for (String name : properties().keySet()) {
            tests.add(new TestFunction("decorative_blocks", "block." + name, "deepfreeze_backport:empty", 200, 0, true, h -> {
                testBlock(h.getLevel(), h.absolutePos(new BlockPos(2, 2, 2)), name);
                h.succeed();
            }));
        }
        for (JsonElement element : recipes()) {
            JsonObject fact = element.getAsJsonObject();
            tests.add(new TestFunction("recipes", "recipe." + fact.get("id").getAsString(), "deepfreeze_backport:empty", 100, 0, true, h -> {
                testRecipe(h.getLevel(), fact); h.succeed();
            }));
        }
        tests.add(new TestFunction("integration", "creative_and_no_snow_stonecutting", "deepfreeze_backport:empty", 100, 0, true, h -> {
            testIntegration(h.getLevel()); h.succeed();
        }));
        return tests;
    }

    static void testBlock(ServerLevel level, BlockPos pos, String name) {
        for (BlockPos clear : BlockPos.betweenClosed(pos.offset(-1,-1,-1),pos.offset(1,1,1))) level.setBlock(clear,Blocks.AIR.defaultBlockState(),2);
        Block b = ForgeBlocks.BLOCKS_BY_ID.get(name).get();
        String[] f = properties().get(name);
        check(b.asItem() instanceof BlockItem, name + " block item");
        check(b.defaultDestroyTime() == Float.parseFloat(f[1]), name + " hardness");
        check(b.getExplosionResistance() == Float.parseFloat(f[2]), name + " resistance");
        check(b.getFriction() == Float.parseFloat(f[3]), name + " friction");
        check(b.getSpeedFactor() == Float.parseFloat(f[4]), name + " speed");
        check(b.getJumpFactor() == Float.parseFloat(f[5]), name + " jump");
        check(b.getStateDefinition().getPossibleStates().size() == Integer.parseInt(f[10]), name + " reference state count");
        check(b.defaultBlockState().instrument().name().equals(f[9]), name + " note instrument");
        boolean snow = name.startsWith("snow_");
        check(b.defaultBlockState().is(snow ? BlockTags.MINEABLE_WITH_SHOVEL : BlockTags.MINEABLE_WITH_PICKAXE), name + " mining tag");
        check(b.defaultBlockState().is(BlockTags.SLABS) == (b instanceof SlabBlock), name + " slab tag");
        check(b.defaultBlockState().is(BlockTags.STAIRS) == (b instanceof StairBlock), name + " stairs tag");
        check(b.defaultBlockState().is(BlockTags.WALLS) == (b instanceof WallBlock), name + " wall tag");
        for (BlockState s : b.getStateDefinition().getPossibleStates()) {
            check(s.requiresCorrectToolForDrops(), name + " requires tool");
            check(!s.isRandomlyTicking() && !s.hasBlockEntity(), name + " passive state");
            check(s.getLightEmission() == 0, name + " emission");
            check(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), NbtUtils.writeBlockState(s)).equals(s), name + " saved state roundtrip " + s);
            BlockState rotated = s;
            for (int i=0;i<4;i++) rotated = rotated.rotate(Rotation.CLOCKWISE_90);
            check(rotated.equals(s), name + " four rotations " + s);
            check(s.mirror(Mirror.LEFT_RIGHT).mirror(Mirror.LEFT_RIGHT).equals(s), name + " mirror " + s);
            level.setBlock(pos, s, 2);
            check(level.getBlockState(pos).equals(s), name + " world state " + s);
            ItemStack tool = new ItemStack(snow ? Items.WOODEN_SHOVEL : Items.WOODEN_PICKAXE);
            List<ItemStack> drops = Block.getDrops(s, level, pos, null, null, tool);
            int expected = s.hasProperty(SlabBlock.TYPE) && s.getValue(SlabBlock.TYPE) == SlabType.DOUBLE ? 2 : 1;
            check(drops.size() == 1 && drops.get(0).is(b.asItem()) && drops.get(0).getCount() == expected, name + " state loot " + s);
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        testPlacement(level, pos, b, name);
        testSurvivalHarvest(level, pos, b, snow, name);
        System.out.println("DEEPFREEZE_BLOCK_PASS " + name + " states=" + b.getStateDefinition().getPossibleStates().size());
    }

    private static BlockState place(ServerLevel level, BlockPos pos, Block b, FakePlayer player, Direction face, double height, boolean water) {
        level.setBlock(pos, water ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(b.asItem(), 64));
        BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, player.getMainHandItem(),
            new BlockHitResult(new Vec3(pos.getX()+0.5, pos.getY()+height, pos.getZ()+0.5), face, pos, false));
        check(((BlockItem)b.asItem()).place(context).consumesAction(), b + " actual BlockItem placement");
        return level.getBlockState(pos);
    }

    private static void testPlacement(ServerLevel level, BlockPos pos, Block b, String name) {
        FakePlayer p = FakePlayerFactory.getMinecraft(level);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        p.setPos(pos.getX()+2, pos.getY()+2, pos.getZ()+2);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
        if (b instanceof RotatedPillarBlock) {
            for (Direction face : Direction.values()) {
                check(place(level,pos,b,p,face,0.5,false).getValue(RotatedPillarBlock.AXIS) == face.getAxis(), name + " axis on " + face);
            }
        } else if (b instanceof StairBlock) {
            for (int yaw : new int[]{0,90,180,270}) {
                p.setYRot(yaw);
                for (Direction face : Direction.values()) {
                    for (double height : new double[]{0.25,0.75}) {
                        BlockState s = place(level,pos,b,p,face,height,false);
                        Half expected = face == Direction.DOWN || (face != Direction.UP && height > 0.5) ? Half.TOP : Half.BOTTOM;
                        check(s.getValue(StairBlock.FACING) == p.getDirection(), name + " facing yaw=" + yaw);
                        check(s.getValue(StairBlock.HALF) == expected, name + " half " + face + "/" + height);
                    }
                }
            }
            check(place(level,pos,b,p,Direction.UP,0.5,true).getValue(StairBlock.WATERLOGGED), name + " waterlogged placement");
            // Actual neighbor shape recomputation for both inner and outer corners.
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState center = b.defaultBlockState().setValue(StairBlock.FACING,facing);
                level.setBlock(pos, center, 2);
                level.setBlock(pos.relative(facing), b.defaultBlockState().setValue(StairBlock.FACING,facing.getClockWise()),2);
                BlockState updated = center.updateShape(facing,level.getBlockState(pos.relative(facing)),level,pos,pos.relative(facing));
                check(updated.getValue(StairBlock.SHAPE) == StairsShape.OUTER_RIGHT, name + " outer corner " + facing);
                level.setBlock(pos.relative(facing),Blocks.AIR.defaultBlockState(),2);
                level.setBlock(pos.relative(facing.getOpposite()),b.defaultBlockState().setValue(StairBlock.FACING,facing.getClockWise()),2);
                updated = center.updateShape(facing.getOpposite(),level.getBlockState(pos.relative(facing.getOpposite())),level,pos,pos.relative(facing.getOpposite()));
                check(updated.getValue(StairBlock.SHAPE) == StairsShape.INNER_RIGHT, name + " inner corner " + facing);
                level.setBlock(pos.relative(facing.getOpposite()),Blocks.AIR.defaultBlockState(),2);
            }
        } else if (b instanceof SlabBlock) {
            for (Direction face : Direction.values()) {
                for (double height : new double[]{0.25,0.75}) {
                    BlockState s = place(level,pos,b,p,face,height,false);
                    SlabType expected = face == Direction.DOWN || (face != Direction.UP && height > 0.5) ? SlabType.TOP : SlabType.BOTTOM;
                    check(s.getValue(SlabBlock.TYPE) == expected,name + " slab half " + face + "/" + height);
                }
            }
            check(place(level,pos,b,p,Direction.UP,0.5,true).getValue(SlabBlock.WATERLOGGED),name + " waterlogged slab");
            // Place a second slab onto the exposed face using the real item path.
            var context = new BlockPlaceContext(level,p,InteractionHand.MAIN_HAND,p.getMainHandItem(),new BlockHitResult(Vec3.atCenterOf(pos).add(0,0.001,0),Direction.UP,pos,false));
            check(((BlockItem)b.asItem()).place(context).consumesAction(),name + " stack slabs");
            check(level.getBlockState(pos).getValue(SlabBlock.TYPE) == SlabType.DOUBLE,name + " double slab");
            check(!level.getBlockState(pos).getValue(SlabBlock.WATERLOGGED),name + " double clears water");
        } else if (b instanceof WallBlock) {
            check(place(level,pos,b,p,Direction.UP,0.5,true).getValue(WallBlock.WATERLOGGED),name + " waterlogged wall");
            for (Direction dir : Direction.Plane.HORIZONTAL) level.setBlock(pos.relative(dir), b.defaultBlockState(),2);
            BlockState connected = place(level,pos,b,p,Direction.UP,0.5,false);
            for (var prop : List.of(WallBlock.NORTH_WALL,WallBlock.EAST_WALL,WallBlock.SOUTH_WALL,WallBlock.WEST_WALL)) {
                check(connected.getValue(prop) != WallSide.NONE,name + " wall connection " + prop.getName());
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) level.setBlock(pos.relative(dir),Blocks.AIR.defaultBlockState(),2);
            testWallCovers(level,pos,b,p,name);
        } else check(place(level,pos,b,p,Direction.UP,0.5,false).is(b),name + " cube placement");
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
    }

    private static void testWallCovers(ServerLevel level,BlockPos pos,Block b,FakePlayer player,String name) {
        Map<String,String[]> reference=new LinkedHashMap<>();
        try(BufferedReader reader=new BufferedReader(resource("/expected/reference-wall-cover.csv"))) {
            reader.lines().skip(1).forEach(line->{String[] row=line.split(",");reference.put(row[0]+":"+row[1],row);});
        }catch(IOException error){throw new UncheckedIOException(error);}
        Direction[] directions={Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
        for(String[] row:reference.values()) {
            int mask=Integer.parseInt(row[1]);
            for(int i=0;i<4;i++)level.setBlock(pos.relative(directions[i]),(mask&(1<<i))!=0?b.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
            Block cover=switch(row[0]){case "block.minecraft.honey_block"->Blocks.HONEY_BLOCK;case "block.minecraft.stone"->Blocks.STONE;default->Blocks.AIR;};
            level.setBlock(pos.above(),cover.defaultBlockState(),2);
            BlockState actual=place(level,pos,b,player,Direction.UP,0.5,false);
            checkWallCover(actual,row,name+" placed cover "+cover+" mask="+mask);
            level.setBlockAndUpdate(pos.above(),Blocks.AIR.defaultBlockState());
            checkWallCover(level.getBlockState(pos),reference.get("block.minecraft.air:"+mask),name+" removed cover mask="+mask);
            level.setBlockAndUpdate(pos.above(),Blocks.HONEY_BLOCK.defaultBlockState());
            checkWallCover(level.getBlockState(pos),reference.get("block.minecraft.honey_block:"+mask),name+" updated honey mask="+mask);
        }
        level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
        for(Direction direction:directions)level.setBlock(pos.relative(direction),Blocks.AIR.defaultBlockState(),2);
    }

    private static void checkWallCover(BlockState actual,String[] row,String message) {
        var sides=List.of(WallBlock.NORTH_WALL,WallBlock.EAST_WALL,WallBlock.SOUTH_WALL,WallBlock.WEST_WALL);
        for(int i=0;i<4;i++)check(actual.getValue(sides.get(i)).getSerializedName().equals(row[i+2]),message+" "+sides.get(i).getName());
        check(actual.getValue(WallBlock.UP)==Boolean.parseBoolean(row[6]),message+" post");
    }

    private static void testSurvivalHarvest(ServerLevel level, BlockPos pos, Block b, boolean snow, String name) {
        FakePlayer p = FakePlayerFactory.getMinecraft(level);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        for (Item tool : new Item[]{Items.AIR,Items.WOODEN_SWORD,Items.WOODEN_PICKAXE,Items.WOODEN_SHOVEL,Items.DIAMOND_PICKAXE,Items.DIAMOND_SHOVEL}) {
            for (boolean silk : new boolean[]{false,true}) {
                level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1)).forEach(ItemEntity::discard);
                ItemStack stack = new ItemStack(tool);
                if (silk && !stack.isEmpty()) stack.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
                p.setItemInHand(InteractionHand.MAIN_HAND,stack);
                if (b instanceof WallBlock && snow) {
                    float actualSpeed=b.defaultBlockState().getDestroyProgress(p,level,pos);
                    float cubeSpeed=ForgeBlocks.BLOCKS_BY_ID.get("snow_bricks").get().defaultBlockState().getDestroyProgress(p,level,pos);
                    check(Math.abs(actualSpeed-cubeSpeed)<0.00001F,name+" snow tool break speed "+tool);
                }
                level.setBlock(pos,b.defaultBlockState(),2);
                check(p.gameMode.destroyBlock(pos),name + " survival destroy " + tool);
                int count = level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1)).stream()
                    .filter(e -> e.getItem().is(b.asItem())).mapToInt(e -> e.getItem().getCount()).sum();
                boolean correct = snow ? (tool == Items.WOODEN_SHOVEL || tool == Items.DIAMOND_SHOVEL)
                    : (tool == Items.WOODEN_PICKAXE || tool == Items.DIAMOND_PICKAXE);
                check(count == (correct ? 1 : 0),name + " survival drops " + tool + " silk=" + silk + " actual=" + count);
            }
        }
        level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1)).forEach(ItemEntity::discard);
    }

    static void testRecipe(ServerLevel level, JsonObject fact) {
        String name = fact.get("id").getAsString();
        Recipe<?> recipe = level.getRecipeManager().byKey(id(name)).orElseThrow(() -> new GameTestAssertException("Missing " + name)).value();
        ItemStack expected = new ItemStack(item(fact.get("output").getAsString()), fact.get("count").getAsInt());
        check(ItemStack.matches(recipe.getResultItem(level.registryAccess()),expected),name + " result");
        if (fact.get("kind").getAsString().equals("stonecutting")) {
            check(recipe instanceof StonecutterRecipe,name + " serializer");
            var container = new SingleRecipeInput(new ItemStack(item(fact.get("inputs").getAsString())));
            StonecutterRecipe stonecut = (StonecutterRecipe)recipe;
            check(stonecut.matches(container,level),name + " stonecutter input");
            check(ItemStack.matches(stonecut.assemble(container,level.registryAccess()),expected),name + " stonecutter assembly");
            container=new SingleRecipeInput(new ItemStack(Items.DIRT));
            check(!stonecut.matches(container,level),name + " reject wrong input");
        } else {
            check(recipe instanceof ShapedRecipe,name + " serializer");
            ShapedRecipe shaped = (ShapedRecipe)recipe;
            JsonArray pattern = fact.getAsJsonArray("pattern");
            int height = pattern.size(), width = pattern.get(0).getAsString().length();
            for (boolean mirror : new boolean[]{false,true}) {
                for (int offsetY=0;offsetY<=3-height;offsetY++) for(int offsetX=0;offsetX<=3-width;offsetX++) {
                    TransientCraftingContainer grid = new TransientCraftingContainer(new AbstractContainerMenu(null,0) {
                        public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p,int slot) { return ItemStack.EMPTY; }
                        public boolean stillValid(net.minecraft.world.entity.player.Player p) { return true; }
                    },3,3);
                    for(int y=0;y<height;y++) for(int x=0;x<width;x++) {
                        char key = pattern.get(y).getAsString().charAt(mirror ? width-x-1 : x);
                        if(key!=' ') grid.setItem((offsetY+y)*3+offsetX+x,new ItemStack(item(fact.getAsJsonObject("inputs").get(String.valueOf(key)).getAsString())));
                    }
                    check(shaped.matches(grid.asCraftInput(),level),name + " crafting offset/mirror");
                    check(ItemStack.matches(shaped.assemble(grid.asCraftInput(),level.registryAccess()),expected),name + " crafting assembly");
                    grid.setItem(0,new ItemStack(Items.DIRT));
                    check(!shaped.matches(grid.asCraftInput(),level),name + " reject wrong crafting input");
                }
            }
        }
        check(level.getServer().getAdvancements().get(id("recipes/building_blocks/"+name))!=null,name + " unlock advancement");
        System.out.println("DEEPFREEZE_RECIPE_PASS " + name);
    }

    static void testIntegration(ServerLevel level) {
        check(level.getRecipeManager().getRecipes().stream().filter(r->com.smartstreamlabs.deepfreeze.registry.NamespaceIds.ENTRIES.stream().anyMatch(row->row.registry().toString().equals("minecraft:recipe")&&row.newId().equals(r.id()))).count()==52,"52 original decorative recipes; Copper Age recipes excluded");
        check(level.getRecipeManager().getAllRecipesFor(RecipeType.STONECUTTING).stream().noneMatch(r->r.value().getResultItem(level.registryAccess()).is(ForgeBlocks.BLOCKS_BY_ID.get("snow_bricks").get().asItem()) ||
            (BuiltInRegistries.ITEM.getKey(r.value().getResultItem(level.registryAccess()).getItem()).getNamespace().equals("minecraft") && BuiltInRegistries.ITEM.getKey(r.value().getResultItem(level.registryAccess()).getItem()).getPath().startsWith("snow_"))),"no snow stonecutting");
        var parameters = new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(),true,level.registryAccess());
        CreativeModeTabs.BUILDING_BLOCKS.location();
        CreativeModeTab building = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.BUILDING_BLOCKS);
        building.buildContents(parameters);
        for (var entry : ForgeBlocks.BLOCKS_BY_ID.values()) {
            check(building.contains(new ItemStack(entry.get())),"building tab " + entry.getId());
        }
        System.out.println("DEEPFREEZE_INTEGRATION_PASS assertions="+assertions);
    }
    private ParityTests() {}
}
