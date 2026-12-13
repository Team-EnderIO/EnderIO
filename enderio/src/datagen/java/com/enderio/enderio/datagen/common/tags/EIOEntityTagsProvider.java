package com.enderio.enderio.datagen.common.tags;

import com.enderio.enderio.api.EnderIOAPI;
import com.enderio.enderio.foundation.tag.EIOTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypeIds;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class EIOEntityTagsProvider extends EntityTypeTagsProvider {
    public EIOEntityTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(packOutput.withModId(EnderIOAPI.MOD_ID), provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(EIOTags.EntityTypes.SOUL_VIAL_DENY_LIST)
            .add(EntityTypeIds.WARDEN)
            .add(EntityTypeIds.CREAKING)
            .addTag(Tags.EntityTypes.CAPTURING_NOT_SUPPORTED)
            .addTag(Tags.EntityTypes.BOSSES);

        this.tag(EIOTags.EntityTypes.SOUL_VIAL_ALLOY_LIST);

        this.tag(EIOTags.EntityTypes.SPAWNER_DENY_LIST)
            .addTag(Tags.EntityTypes.BOSSES)
            .add(EntityTypeIds.WARDEN)
            .add(EntityTypeIds.CREAKING);

        this.tag(EIOTags.EntityTypes.SPAWNER_ALLOW_LIST);

        // TODO: Add Mekanism baby variants.
        this.tag(EIOTags.EntityTypes.ZOMBIES)
            .addTag(EntityTypeTags.ZOMBIES);

        this.tag(EIOTags.EntityTypes.CREEPERS)
            .add(EntityTypeIds.CREEPER);

        this.tag(EIOTags.EntityTypes.ENDERMEN)
            .add(EntityTypeIds.ENDERMAN);
    }
}
