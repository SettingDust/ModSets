package settingdust.mod_sets.minecraft.v26_1.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import settingdust.mod_sets.minecraft.RuleTabButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import me.fzzyhmstrs.fzzy_config.annotations.Action;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import java.util.function.Function;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.mod_sets.minecraft.v26_1.game.RulePageTab;
import settingdust.mod_sets.minecraft.RuleTabs;
import settingdust.mod_sets.minecraft.RuleTabScreen;

@Mixin(targets = "me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen", remap = false)
abstract class RuleTabHeaderMixin implements RuleTabScreen {
    @Shadow @Final private String scope;
    @Shadow private Screen parent;
    @Shadow private HeaderAndFooterLayout layout;
    @Unique private RuleTabButton modSetsSelectedTab;

    @Override public String modSetsScope() { return scope; }
    @Override public Screen modSetsParent() { return parent; }

    // Only the inactive forwarding slot between search and Changes is repurposed.
    @ModifyArg(method = "initFooter()V", index = 1, require = 1, allow = 1,
        slice = @Slice(from = @At(value = "NEW", target = "me/fzzyhmstrs/fzzy_config/screen/widget/LayoutClickableWidget"),
                       to = @At(value = "NEW", target = "me/fzzyhmstrs/fzzy_config/screen/widget/internal/ChangesWidget")),
        at = @At(value = "INVOKE", target = "Lme/fzzyhmstrs/fzzy_config/screen/widget/custom/CustomButtonWidget$Builder;textures"))
    private Identifier modSetsRestartSprite(Identifier original) {
        return RuleTabs.showRestart(scope) ? Action.RESTART.getSprite() : original;
    }

    @ModifyArg(method = "initFooter()V", index = 0, require = 1, allow = 1,
        slice = @Slice(from = @At(value = "NEW", target = "me/fzzyhmstrs/fzzy_config/screen/widget/LayoutClickableWidget"),
                       to = @At(value = "NEW", target = "me/fzzyhmstrs/fzzy_config/screen/widget/internal/ChangesWidget")),
        at = @At(value = "INVOKE", target = "Lme/fzzyhmstrs/fzzy_config/screen/widget/custom/CustomButtonWidget$Builder;tooltipSupplier"))
    private Function<Boolean, Component> modSetsRestartTooltip(Function<Boolean, Component> original) {
        return RuleTabs.showRestart(scope) ? RuleTabs.restartTooltip(original) : original;
    }

    @Inject(method = "initHeader", at = @At("HEAD"), cancellable = true)
    private void modSetsAddTabs(CallbackInfo ci) {
        modSetsSelectedTab = RuleTabs.addHeader(scope, ((Screen) (Object) this).width, layout, RulePageTab::new);
        if (modSetsSelectedTab != null) ci.cancel();
    }

    @ModifyArg(method = "drawHeaderAndFooterSeparators", index = 7,
        at = @At(value = "INVOKE", target = "Lme/fzzyhmstrs/fzzy_config/util/RenderUtil;drawTex", ordinal = 0))
    private int modSetsHeaderSeparatorHeight(int height) {
        return modSetsSelectedTab != null ? 0 : height;
    }

    @Inject(method = "drawHeaderAndFooterSeparators", at = @At("TAIL"))
    private void modSetsDrawTabBorder(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (modSetsSelectedTab == null) return;
        int bottom = modSetsSelectedTab.getY() + modSetsSelectedTab.getHeight();
        int left = modSetsSelectedTab.getX();
        int right = left + modSetsSelectedTab.getWidth();
        int width = ((Screen) (Object) this).width;
        graphics.fill(0, bottom - 1, left, bottom, 0xFF888888);
        graphics.fill(right, bottom - 1, width, bottom, 0xFF888888);
    }

    @ModifyVariable(method = "setParent", at = @At("HEAD"), argsOnly = true)
    private Screen modSetsTabParent(Screen previous) {
        return RuleTabs.parent(scope, previous);
    }
}
