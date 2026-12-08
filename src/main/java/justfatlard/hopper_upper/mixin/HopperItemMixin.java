package justfatlard.hopper_upper.mixin;

import justfatlard.hopper_upper.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class HopperItemMixin {
	/** Vanilla's own test: the block can stand there, and nothing - a mob, a player - is in the way. */
	@Shadow protected abstract boolean canPlace(BlockPlaceContext context, BlockState state);

	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void onUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		BlockItem self = (BlockItem) (Object) this;

		// Only intercept vanilla hopper placement
		if (self.asItem() != Items.HOPPER) {
			return;
		}

		// Check if targeting the bottom face of a block (placing upward)
		Direction side = context.getClickedFace();
		if (side != Direction.DOWN) {
			return;
		}

		Level world = context.getLevel();
		if (world.isClientSide()) {
			cir.setReturnValue(InteractionResult.SUCCESS);
			return;
		}

		BlockPlaceContext placementContext = new BlockPlaceContext(context);
		BlockPos pos = placementContext.getClickedPos();

		if (!placementContext.canPlace()) {
			cir.setReturnValue(InteractionResult.FAIL);
			return;
		}

		BlockState state = Main.UPWARD_HOPPER_BLOCK.getStateForPlacement(placementContext);
		// The replaceable check above says nothing about who is standing there: without this a
		// hopper went down inside a mob or the player's own feet.
		if (state == null || !this.canPlace(placementContext, state)) {
			cir.setReturnValue(InteractionResult.FAIL);
			return;
		}

		if (world.setBlock(pos, state, 11)) {
			ItemStack stack = context.getItemInHand();

			// What the hopper item carries - a name given at an anvil - goes onto the hopper, as
			// vanilla's own placing does, and before the stack is spent: a stack of one is empty
			// once shrunk, with nothing left on it to read.
			BlockEntity hopper = world.getBlockEntity(pos);
			if (hopper != null) {
				hopper.applyComponentsFromItemStack(stack);
				hopper.setChanged();
			}

			if (world instanceof ServerLevel serverWorld) {
				state.getBlock().setPlacedBy(serverWorld, pos, state, context.getPlayer(), stack);
			}

			if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
				stack.shrink(1);
			}

			BlockSoundSet soundGroup = state.getSounds(world);
			soundGroup.placeSound().ifPresent(place -> world.playSound(null, pos, place.value(), SoundSource.BLOCKS,
				(soundGroup.volume() + 1.0F) / 2.0F, soundGroup.pitch() * 0.8F));
			world.gameEvent(context.getPlayer(), GameEvent.BLOCK_PLACE, pos);

			cir.setReturnValue(InteractionResult.SUCCESS);
		} else {
			cir.setReturnValue(InteractionResult.FAIL);
		}
	}
}
