package dev.skypicker.mixin;

import dev.skypicker.Sky;
import dev.skypicker.SkyPicker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public class EnvironmentAttributeProbeMixin {
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void skypicker$recolor(EnvironmentAttribute<?> attribute, float partialTicks,
                                   CallbackInfoReturnable<Object> cir) {
        Sky sky = SkyPicker.current;
        var level = Minecraft.getInstance().level;
        if (sky == Sky.VANILLA || level == null || level.dimension() != Level.OVERWORLD) return;

        if (attribute == EnvironmentAttributes.SKY_COLOR) cir.setReturnValue(sky.top);
        else if (attribute == EnvironmentAttributes.FOG_COLOR) cir.setReturnValue(sky.horizon);
        else if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) cir.setReturnValue(sky.stars);
    }
}
