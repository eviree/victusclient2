package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.LinkedHashMap;
import java.util.Map;

/** Adds a full contents summary (all items, totals, slots used) to shulker box tooltips. */
public class ShulkerTooltipsModule extends Module {
    public static ShulkerTooltipsModule INSTANCE;

    public ShulkerTooltipsModule() {
        super("Shulker Tooltips", Category.UTILITY);
        INSTANCE = this;
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            ShulkerTooltipsModule m = INSTANCE;
            if (m == null || !m.enabled) return;
            if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof ShulkerBoxBlock)) return;
            ContainerComponent cc = stack.get(DataComponentTypes.CONTAINER);
            if (cc == null) return;
            Map<String, Integer> agg = new LinkedHashMap<>();
            int slots = 0;
            for (ItemStack s : cc.iterateNonEmpty()) {
                slots++;
                agg.merge(s.getName().getString(), s.getCount(), Integer::sum);
            }
            lines.add(Text.literal("Contents: " + slots + "/27 slots").formatted(Formatting.LIGHT_PURPLE));
            if (slots == 0) { lines.add(Text.literal("  Empty").formatted(Formatting.GRAY)); return; }
            int shown = 0;
            for (Map.Entry<String, Integer> e : agg.entrySet()) {
                if (shown++ >= 14) { lines.add(Text.literal("  ...").formatted(Formatting.GRAY)); break; }
                lines.add(Text.literal("  " + e.getValue() + "x " + e.getKey()).formatted(Formatting.GRAY));
            }
        });
    }
}
