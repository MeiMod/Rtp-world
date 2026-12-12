package com.example.rtp;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RtpWorld implements ModInitializer {
	public static final String MOD_ID = "rtp-world";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final int DEFAULT_RADIUS = 1000;
	private static final int MAX_RADIUS = 30_000_000;

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(Commands.literal("rtp")
						.requires(source -> source.hasPermission(0))
						.executes(context -> runRtp(context.getSource(), DEFAULT_RADIUS))
						.then(Commands.argument("radius", IntegerArgumentType.integer(1, MAX_RADIUS))
								.executes(context -> runRtp(context.getSource(),
										IntegerArgumentType.getInteger(context, "radius"))))));
	}

	private static int runRtp(CommandSourceStack source, int radius) {
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		} catch (CommandSyntaxException e) {
			source.sendFailure(Component.literal("Команду /rtp может использовать только игрок."));
			return 0;
		}
		return RtpCommand.execute(player, radius);
	}
}
