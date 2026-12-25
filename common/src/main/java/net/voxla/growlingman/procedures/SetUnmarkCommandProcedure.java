package net.voxla.growlingman.procedures;

import net.minecraft.commands.arguments.DoubleArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;
import net.voxla.growlingman.network.GrowlingManModVariables;

public class SetUnmarkCommandProcedure {
	public static void execute(CommandContext<CommandSourceStack> arguments, Entity entity) {
		if (entity != null) {
			double _setval = DoubleArgument.getDouble(arguments, "unmark_number");
			{
				GrowlingManModVariables.PlayerVariables _vars = GrowlingManModVariables.of(entity);
				_vars.BadActionTimer = _setval;
				_vars.syncPlayerVariables(entity);
			}
		}
	}
}
