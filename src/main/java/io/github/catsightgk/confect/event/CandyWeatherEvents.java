package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.world.CCDimensions;
import io.github.catsightgk.confect.world.CandyPrecipitation;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Confect.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CandyWeatherEvents {
    private static final int CAULDRON_SCAN_RADIUS = 6;
    private static final int CAULDRON_SCAN_DIAMETER = 2 * CAULDRON_SCAN_RADIUS + 1;
    private static final Pattern WEATHER_COMMAND =
            Pattern.compile(
                    "(?:^|\\s)(?:minecraft:)?weather\\s+(clear|rain|thunder)(?:\\s+(\\S+))?\\s*$");

    private CandyWeatherEvents() {}

    @SubscribeEvent
    public static void onWeatherCommand(CommandEvent event) {
        var parsed = event.getParseResults();
        var source = parsed.getContext().getSource();
        if (!parsed.getExceptions().isEmpty() || !source.hasPermission(2)) {
            return;
        }
        String command = parsed.getReader().getString().trim();
        var matcher =
                WEATHER_COMMAND.matcher(command.startsWith("/") ? command.substring(1) : command);
        if (!matcher.find()) {
            return;
        }
        ServerLevel candyWorld = source.getServer().getLevel(CCDimensions.CANDY_WORLD);
        if (candyWorld == null) {
            return;
        }

        String weather = matcher.group(1);
        String durationArgument = matcher.group(2);
        int duration =
                durationArgument != null
                        ? parseWeatherDuration(durationArgument)
                        : defaultWeatherDuration(candyWorld, weather);
        if (duration < 0) {
            return;
        }
        ServerLevel weatherOwner = source.getServer().overworld();
        switch (weather) {
            case "clear" -> weatherOwner.setWeatherParameters(duration, 0, false, false);
            case "rain" -> weatherOwner.setWeatherParameters(0, duration, true, false);
            case "thunder" -> weatherOwner.setWeatherParameters(0, duration, true, true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)
                || !CCDimensions.CANDY_WORLD.equals(level.dimension())
                || !level.isRaining()) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            scanOneChunkForCauldrons(level, player);
        }
    }

    @SubscribeEvent
    public static void onRightClickCauldron(PlayerInteractEvent.RightClickBlock event) {
        var level = event.getLevel();
        var pos = event.getPos();
        if (!CCDimensions.CANDY_WORLD.equals(level.dimension())
                || !event.getItemStack().is(Items.MILK_BUCKET)
                || !level.getBlockState(pos).is(Blocks.CAULDRON)) {
            return;
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
        if (level.isClientSide) {
            return;
        }
        var player = event.getEntity();
        player.setItemInHand(
                event.getHand(),
                ItemUtils.createFilledResult(
                        event.getItemStack(), player, new ItemStack(Items.BUCKET)));
        level.setBlockAndUpdate(
                pos,
                CCBlocks.MILK_CAULDRON
                        .get()
                        .defaultBlockState()
                        .setValue(LayeredCauldronBlock.LEVEL, 3));
        player.awardStat(Stats.FILL_CAULDRON);
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
    }

    private static void scanOneChunkForCauldrons(ServerLevel level, ServerPlayer player) {
        int sequence =
                Math.floorMod(
                        (int) (level.getGameTime() + player.getId() * 31L),
                        CAULDRON_SCAN_DIAMETER * CAULDRON_SCAN_DIAMETER);
        var playerChunk = player.chunkPosition();
        int chunkX = playerChunk.x + sequence % CAULDRON_SCAN_DIAMETER - CAULDRON_SCAN_RADIUS;
        int chunkZ = playerChunk.z + sequence / CAULDRON_SCAN_DIAMETER - CAULDRON_SCAN_RADIUS;
        var chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null) {
            return;
        }

        var milkCauldron = CCBlocks.MILK_CAULDRON.get();
        var pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                pos.set(
                        (chunkX << 4) + x,
                        chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z),
                        (chunkZ << 4) + z);
                var state = chunk.getBlockState(pos);
                var block = state.getBlock();
                if (block != Blocks.CAULDRON
                        && block != Blocks.WATER_CAULDRON
                        && block != Blocks.POWDER_SNOW_CAULDRON
                        && block != milkCauldron) {
                    continue;
                }
                if (!level.canSeeSky(pos.above())) {
                    continue;
                }
                if (block == Blocks.POWDER_SNOW_CAULDRON) {
                    level.setBlockAndUpdate(pos.immutable(), Blocks.CAULDRON.defaultBlockState());
                } else if ((block != milkCauldron || state.getValue(LayeredCauldronBlock.LEVEL) < 3)
                        && CandyPrecipitation.at(level, pos) == Biome.Precipitation.RAIN) {
                    if (block == Blocks.WATER_CAULDRON) {
                        level.setBlockAndUpdate(
                                pos.immutable(),
                                milkCauldron
                                        .defaultBlockState()
                                        .setValue(
                                                LayeredCauldronBlock.LEVEL,
                                                state.getValue(LayeredCauldronBlock.LEVEL)));
                    } else if (level.random.nextInt(10) == 0) {
                        level.setBlockAndUpdate(
                                pos.immutable(),
                                block == Blocks.CAULDRON
                                        ? milkCauldron.defaultBlockState()
                                        : state.cycle(LayeredCauldronBlock.LEVEL));
                    }
                }
            }
        }
    }

    private static int parseWeatherDuration(String value) {
        try {
            int last = value.length() - 1;
            char suffix = value.charAt(last);
            int multiplier =
                    switch (suffix) {
                        case 'd' -> 24000;
                        case 's' -> 20;
                        case 't' -> 1;
                        default -> Character.isDigit(suffix) ? 1 : -1;
                    };
            long amount =
                    Long.parseLong(Character.isDigit(suffix) ? value : value.substring(0, last));
            long ticks = amount * multiplier;
            return ticks >= 1 && ticks <= Integer.MAX_VALUE ? (int) ticks : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static int defaultWeatherDuration(ServerLevel level, String weather) {
        return switch (weather) {
            case "clear" -> level.random.nextInt(12000) + 6000;
            case "rain" -> level.random.nextInt(12000) + 12000;
            case "thunder" -> level.random.nextInt(12000) + 3600;
            default -> -1;
        };
    }
}
