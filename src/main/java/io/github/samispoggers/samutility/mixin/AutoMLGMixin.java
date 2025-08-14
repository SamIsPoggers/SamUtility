package io.github.samispoggers.samutility.mixin;

import io.github.samispoggers.samutility.config.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class AutoMLGMixin {

    @Unique private boolean mlgActive = false;
    @Unique private boolean hasPlaced = false;
    @Unique private int pickupTimer = -1;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) return;

        if (!ConfigManager.config.autoMLGEnabled) return;

        // Handle scheduled pickup click
        if (pickupTimer >= 0) {
            pickupTimer--;
            if (pickupTimer == 0) {
                ((MinecraftClientInvoker) client).invokeDoItemUse();
                pickupTimer = -1;
            }
        }

        // Reset state on ground / gliding
        if (player.isOnGround() || player.isGliding()) {
            mlgActive = false;
            hasPlaced = false;
            return;
        }

        double fallDist = player.fallDistance;
        double velocity = -player.getVelocity().y;
        if (velocity <= 0) return;

        double ground = distanceToGround(player);
        double eta = ground / velocity;

        // Phase 1: prepare water bucket early
        if (!mlgActive && fallDist >= 4 && eta <= 8 && eta > 5) {
            int slot = findWaterBucket(player.getInventory());
            if (slot != -1 && player.getInventory().getSelectedSlot() != slot) {
                player.getInventory().setSelectedSlot(slot);
            }
            mlgActive = true;
        }

        // Phase 2: look down before impact
        if (mlgActive && eta <= 3) {
            player.setPitch(90f);
        }

        // Phase 3: spam place water for last ~4 ticks
        if (mlgActive && eta <= 4) {
            ((MinecraftClientInvoker) client).invokeDoItemUse();

            // Schedule pickup once, on first placement tick
            if (!hasPlaced) {
                pickupTimer = 5; // 0.25s after place
                hasPlaced = true;
            }
        }
    }

    @Unique
    private double distanceToGround(ClientPlayerEntity player) {
        Vec3d start = player.getPos();
        Vec3d end = start.add(0, -50, 0);
        BlockHitResult hit = player.getWorld().raycast(
                new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.NONE, player)
        );
        return hit.getType() == HitResult.Type.BLOCK ?
                start.y - hit.getPos().y : 255;
    }

    @Unique
    private int findWaterBucket(PlayerInventory inv) {
        for (int i = 0; i < 9; i++) {
            if (inv.getStack(i).getItem() == Items.WATER_BUCKET) return i;
        }
        return -1;
    }
}
