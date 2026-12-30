package com.example.m4mod;

import com.example.m4mod.client.KnifeRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class KnifeItem extends SwordItem {
    public final String kind;

    public KnifeItem(String kind, int bonus, Properties p) {
        super(Tiers.IRON, bonus, -1.6f, p);
        this.kind = kind;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private KnifeRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new KnifeRenderer();
                return renderer;
            }
        });
    }
}
