package io.github.catsightgk.confect.integration.jade;

import io.github.catsightgk.confect.block.AlchemyTableBlock;
import io.github.catsightgk.confect.block.SugarFactoryBlock;
import io.github.catsightgk.confect.block.entity.AlchemyTableBlockEntity;
import io.github.catsightgk.confect.block.entity.SugarFactoryBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class ConfectJadePlugin implements IWailaPlugin {
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(
                AlchemyTableJadeProvider.INSTANCE, AlchemyTableBlockEntity.class);
        registration.registerFluidStorage(
                AlchemyTableFluidJadeProvider.INSTANCE, AlchemyTableBlockEntity.class);
        registration.registerBlockDataProvider(
                SugarFactoryJadeProvider.INSTANCE, SugarFactoryBlockEntity.class);
    }

    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(
                AlchemyTableJadeProvider.INSTANCE, AlchemyTableBlock.class);
        registration.registerFluidStorageClient(AlchemyTableFluidJadeProvider.INSTANCE);
        registration.registerBlockComponent(
                SugarFactoryJadeProvider.INSTANCE, SugarFactoryBlock.class);
    }
}
