package com.irtimaled.bbor.client.gui;

import com.irtimaled.bbor.client.config.Setting;
import com.irtimaled.bbor.client.providers.SpawnableBlocksProvider;
import net.minecraft.client.resources.language.I18n;

public class SafeLightSettingsSlider extends IntSettingSlider {
    SafeLightSettingsSlider(int width, Setting<Integer> setting) {
        super(width, 0, 15, I18n.get("bbor.options.safe_light", "%s"), setting);
        this.setInitialPosition();
    }

    @Override
    protected void onProgressChanged() {
        super.onProgressChanged();
        SpawnableBlocksProvider.scheduleRecalculation();
    }
}
