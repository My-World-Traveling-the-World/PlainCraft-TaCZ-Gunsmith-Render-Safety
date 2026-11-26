package local.plaincraft.taczsafety.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TaCZ's {@code GunSmithTableScreen.renderIngredient} computes an icon index with
 * {@code (int)(currentTimeMillis()/1000) % items.length} where {@code items} comes
 * from {@code Ingredient.getItems()} (intermediary {@code method_8105}). When a
 * gun-pack recipe references a material whose tag resolves to nothing, that call
 * returns an empty array and the modulo throws {@code ArithmeticException: / by zero}.
 *
 * <p>This mixin redirects the {@code getItems()} call so an empty candidate list is
 * replaced with a single {@link ItemStack#EMPTY}; the slot then renders as an unmet
 * ingredient instead of crashing the client.
 *
 * <p>The target is the third-party TaCZ mod, so the class is {@code remap = false} and
 * the invocation target is written in Fabric intermediary names (verified against the
 * TaCZ jar: {@code net/minecraft/class_1856.method_8105()[Lnet/minecraft/class_1799;}).
 */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.gui.GunSmithTableScreen", remap = false)
public abstract class GunSmithTableScreenSafetyMixin {

    private static volatile boolean plaincraft$reportedEmptyIngredient;

    @Redirect(
            method = "renderIngredient",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/class_1856;method_8105()[Lnet/minecraft/class_1799;"
            )
    )
    private ItemStack[] plaincraft$guardEmptyIngredientItems(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        if (items == null || items.length == 0) {
            if (!plaincraft$reportedEmptyIngredient) {
                plaincraft$reportedEmptyIngredient = true;
                System.out.println("[PlainCraft TACZ gunsmith safety] guarded an empty ingredient (avoided / by zero).");
            }
            return new ItemStack[]{ItemStack.EMPTY};
        }
        return items;
    }
}
