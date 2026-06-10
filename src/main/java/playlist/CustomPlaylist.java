package playlist;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomPlaylist implements ModInitializer {
	public static final String MOD_ID = "custom-playlist";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceLocation BATTLE_MUSIC_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "battle_broken_sky");
	public static final SoundEvent BATTLE_MUSIC =
			SoundEvent.createVariableRangeEvent(BATTLE_MUSIC_ID);

	public static final ResourceLocation CHAOS_CONSTRUCT_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "chaos_construct");
	public static final SoundEvent CHAOS_CONSTRUCT =
			SoundEvent.createVariableRangeEvent(CHAOS_CONSTRUCT_ID);

	public static final ResourceLocation PLAYING_WITH_FIRE_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "playing_with_fire");
	public static final SoundEvent PLAYING_WITH_FIRE =
			SoundEvent.createVariableRangeEvent(PLAYING_WITH_FIRE_ID);
	public static final ResourceLocation DECISIVE_BATTLE_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "decisive_battle");
	public static final SoundEvent DECISIVE_BATTLE =
			SoundEvent.createVariableRangeEvent(DECISIVE_BATTLE_ID);
	public static final ResourceLocation VOID_SWORDFIGHT_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "void_swordfight");
	public static final SoundEvent VOID_SWORDFIGHT =
			SoundEvent.createVariableRangeEvent(VOID_SWORDFIGHT_ID);
	public static final ResourceLocation ABOVE_THE_LAW_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "above_the_law");
	public static final SoundEvent ABOVE_THE_LAW =
			SoundEvent.createVariableRangeEvent(ABOVE_THE_LAW_ID);
	public static final ResourceLocation MECHANICAL_GOD_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "mechanical_god");
	public static final SoundEvent MECHANICAL_GOD =
			SoundEvent.createVariableRangeEvent(MECHANICAL_GOD_ID);
	public static final ResourceLocation PLAYFUL_MASSACRE_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "playful_massacre");
	public static final SoundEvent PLAYFUL_MASSACRE =
			SoundEvent.createVariableRangeEvent(PLAYFUL_MASSACRE_ID);
	public static final ResourceLocation THE_GREAT_MASSACRE_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "the_great_massacre");
	public static final SoundEvent THE_GREAT_MASSACRE =
			SoundEvent.createVariableRangeEvent(THE_GREAT_MASSACRE_ID);
	public static final ResourceLocation TINY_SAND_RAT_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "tiny_sand_rat");
	public static final SoundEvent TINY_SAND_RAT =
			SoundEvent.createVariableRangeEvent(TINY_SAND_RAT_ID);


	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.SOUND_EVENT, ABOVE_THE_LAW_ID, ABOVE_THE_LAW);
		Registry.register(BuiltInRegistries.SOUND_EVENT, PLAYFUL_MASSACRE_ID, PLAYFUL_MASSACRE);
		Registry.register(BuiltInRegistries.SOUND_EVENT, THE_GREAT_MASSACRE_ID, THE_GREAT_MASSACRE);
		Registry.register(BuiltInRegistries.SOUND_EVENT, TINY_SAND_RAT_ID, TINY_SAND_RAT);
		Registry.register(BuiltInRegistries.SOUND_EVENT, MECHANICAL_GOD_ID, MECHANICAL_GOD);
		Registry.register(BuiltInRegistries.SOUND_EVENT, BATTLE_MUSIC_ID, BATTLE_MUSIC);
		Registry.register(BuiltInRegistries.SOUND_EVENT, CHAOS_CONSTRUCT_ID, CHAOS_CONSTRUCT);
		Registry.register(BuiltInRegistries.SOUND_EVENT, PLAYING_WITH_FIRE_ID, PLAYING_WITH_FIRE);
		Registry.register(BuiltInRegistries.SOUND_EVENT, DECISIVE_BATTLE_ID, DECISIVE_BATTLE);
		Registry.register(BuiltInRegistries.SOUND_EVENT, VOID_SWORDFIGHT_ID, VOID_SWORDFIGHT);
		LOGGER.info("CustomPlaylist loaded!");
	}
}