package net.voxla.growlingman.command;

import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.voxla.growlingman.port.bus.RegisterCommandsEvent;
import net.voxla.growlingman.port.bus.SubscribeEvent;
import net.voxla.growlingman.port.bus.EventBusSubscriber;
import net.voxla.growlingman.procedures.DevOverlayProcProcedure;
import net.voxla.growlingman.procedures.SetGMAIProcedure;
import net.voxla.growlingman.procedures.SetMarkedCommandProcedure;
import net.voxla.growlingman.procedures.SetSpawnTimeCommandProcedure;
import net.voxla.growlingman.procedures.SetUnmarkCommandProcedure;

@EventBusSubscriber
public class GMCommandsCommand {
	@SubscribeEvent
	public static void registerCommand(RegisterCommandsEvent event) {
		event.getDispatcher()
			.register(
				(LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
											"growling_man_dev"
										)
										.requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS)))
									.then(
										Commands.literal("set_mark")
											.then(Commands.argument("mark_number", DoubleArgument.doubleArg(0.0, 144000.0)).executes(arguments -> {
												Level world = arguments.getSource().getLevel();
												double x = ((CommandSourceStack)arguments.getSource()).getPosition().x();
												double y = ((CommandSourceStack)arguments.getSource()).getPosition().y();
												double z = ((CommandSourceStack)arguments.getSource()).getPosition().z();
												Entity entity = ((CommandSourceStack)arguments.getSource()).getEntity();
												if (entity == null && world instanceof ServerLevel _servLevel) {
													entity = net.voxla.growlingman.port.platform.Platform.INSTANCE.fakePlayer(_servLevel);
												}

												Direction direction = Direction.DOWN;
												if (entity != null) {
													direction = entity.getDirection();
												}

												SetMarkedCommandProcedure.execute(arguments, entity);
												return 0;
											}))
									))
								.then(
									Commands.literal("set_unmark")
										.then(Commands.argument("unmark_number", DoubleArgument.doubleArg(0.0, 9000.0)).executes(arguments -> {
											Level world = arguments.getSource().getLevel();
											double x = ((CommandSourceStack)arguments.getSource()).getPosition().x();
											double y = ((CommandSourceStack)arguments.getSource()).getPosition().y();
											double z = ((CommandSourceStack)arguments.getSource()).getPosition().z();
											Entity entity = ((CommandSourceStack)arguments.getSource()).getEntity();
											if (entity == null && world instanceof ServerLevel _servLevel) {
												entity = net.voxla.growlingman.port.platform.Platform.INSTANCE.fakePlayer(_servLevel);
											}

											Direction direction = Direction.DOWN;
											if (entity != null) {
												direction = entity.getDirection();
											}

											SetUnmarkCommandProcedure.execute(arguments, entity);
											return 0;
										}))
								))
							.then(
								Commands.literal("set_closest_gm_ai")
									.then(Commands.argument("ai_number", DoubleArgument.doubleArg(0.0, 25.0)).executes(arguments -> {
										Level world = arguments.getSource().getLevel();
										double x = ((CommandSourceStack)arguments.getSource()).getPosition().x();
										double y = ((CommandSourceStack)arguments.getSource()).getPosition().y();
										double z = ((CommandSourceStack)arguments.getSource()).getPosition().z();
										Entity entity = ((CommandSourceStack)arguments.getSource()).getEntity();
										if (entity == null && world instanceof ServerLevel _servLevel) {
											entity = net.voxla.growlingman.port.platform.Platform.INSTANCE.fakePlayer(_servLevel);
										}

										Direction direction = Direction.DOWN;
										if (entity != null) {
											direction = entity.getDirection();
										}

										SetGMAIProcedure.execute(world, x, y, z, arguments);
										return 0;
									}))
							))
						.then(
							Commands.literal("set_spawn_timer")
								.then(Commands.argument("spawn_time_number", DoubleArgument.doubleArg(25.0, 35.0)).executes(arguments -> {
									Level world = arguments.getSource().getLevel();
									double x = ((CommandSourceStack)arguments.getSource()).getPosition().x();
									double y = ((CommandSourceStack)arguments.getSource()).getPosition().y();
									double z = ((CommandSourceStack)arguments.getSource()).getPosition().z();
									Entity entity = ((CommandSourceStack)arguments.getSource()).getEntity();
									if (entity == null && world instanceof ServerLevel _servLevel) {
										entity = net.voxla.growlingman.port.platform.Platform.INSTANCE.fakePlayer(_servLevel);
									}

									Direction direction = Direction.DOWN;
									if (entity != null) {
										direction = entity.getDirection();
									}

									SetSpawnTimeCommandProcedure.execute(world, arguments);
									return 0;
								}))
						))
					.then(Commands.literal("show_dev_overlay").then(Commands.argument("dev_overlay", BooleanArgument.bool()).executes(arguments -> {
						Level world = arguments.getSource().getLevel();
						double x = ((CommandSourceStack)arguments.getSource()).getPosition().x();
						double y = ((CommandSourceStack)arguments.getSource()).getPosition().y();
						double z = ((CommandSourceStack)arguments.getSource()).getPosition().z();
						Entity entity = ((CommandSourceStack)arguments.getSource()).getEntity();
						if (entity == null && world instanceof ServerLevel _servLevel) {
							entity = net.voxla.growlingman.port.platform.Platform.INSTANCE.fakePlayer(_servLevel);
						}

						Direction direction = Direction.DOWN;
						if (entity != null) {
							direction = entity.getDirection();
						}

						DevOverlayProcProcedure.execute(world, arguments);
						return 0;
					})))
			);
	}
}
