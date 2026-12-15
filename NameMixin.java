package pvp.tiers;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class NameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void pvptiers$addTier(CallbackInfoReturnable<Text> info) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        Text tag = Tiers.get(player.getName().getString());
        if (tag != null) info.setReturnValue(info.getReturnValue().copy().append(tag));
    }
}
