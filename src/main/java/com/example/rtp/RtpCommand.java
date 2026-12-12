package com.example.rtp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;

/** Логика команды /rtp: поиск безопасного места и телепортация. */
public final class RtpCommand {
	private static final int MAX_ATTEMPTS = 20;

	private RtpCommand() {
	}

	/**
	 * Телепортирует игрока в случайную безопасную точку в пределах радиуса.
	 *
	 * @return 1 при успехе, 0 если место не найдено
	 */
	public static int execute(ServerPlayer player, int radius) {
		ServerLevel level = player.serverLevel();
		RandomSource random = player.getRandom();

		for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
			// Случайная точка в круге вокруг игрока (равномерно по площади)
			double angle = random.nextDouble() * Math.PI * 2.0;
			double distance = Math.sqrt(random.nextDouble()) * radius;
			int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
			int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);

			// Проверяем границу мира до загрузки, чтобы не создавать лишние чанки
			if (!level.getWorldBorder().isWithinBounds(new BlockPos(x, 0, z))) {
				continue;
			}

			// Обязательно: для незагруженного чанка getHeight вернёт дно мира
			level.getChunk(x >> 4, z >> 4);

			Optional<BlockPos> found = findSafePos(level, x, z);
			if (found.isPresent()) {
				teleport(player, level, found.get());
				return 1;
			}
		}

		player.displayClientMessage(Component.literal("Не удалось найти безопасное место"), false);
		return 0;
	}

	private static Optional<BlockPos> findSafePos(ServerLevel level, int x, int z) {
		if (!level.dimensionType().hasCeiling()) {
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos pos = new BlockPos(x, y, z);
			return isSafe(level, pos) ? Optional.of(pos) : Optional.empty();
		}

		// В Незере карта высот указывает на крышу из бедрока, поэтому ищем под ней сверху вниз
		int minY = level.getMinBuildHeight();
		for (int y = minY + level.dimensionType().logicalHeight() - 2; y > minY; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			if (isSafe(level, pos)) {
				return Optional.of(pos);
			}
		}
		return Optional.empty();
	}

	/** Под ногами твёрдый блок, а на уровне ног и головы воздух. */
	private static boolean isSafe(ServerLevel level, BlockPos feet) {
		BlockPos ground = feet.below();
		BlockPos head = feet.above();
		if (!level.isInWorldBounds(ground) || !level.isInWorldBounds(head)) {
			return false;
		}

		BlockState groundState = level.getBlockState(ground);
		return groundState.getFluidState().isEmpty()
				&& groundState.isFaceSturdy(level, ground, Direction.UP)
				&& !groundState.is(Blocks.MAGMA_BLOCK)
				&& level.getBlockState(feet).isAir()
				&& level.getBlockState(head).isAir();
	}

	private static void teleport(ServerPlayer player, ServerLevel level, BlockPos pos) {
		double x = pos.getX() + 0.5;
		double y = pos.getY();
		double z = pos.getZ() + 0.5;

		player.teleportTo(level, x, y, z, player.getYRot(), player.getXRot());
		// Иначе можно получить урон, если ввести команду во время падения
		player.resetFallDistance();

		level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
		player.displayClientMessage(Component.literal(
				"Вы телепортированы: X=%d, Y=%d, Z=%d".formatted(pos.getX(), pos.getY(), pos.getZ())), false);
	}
}
