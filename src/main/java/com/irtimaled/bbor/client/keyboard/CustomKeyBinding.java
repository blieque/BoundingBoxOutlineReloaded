package com.irtimaled.bbor.client.keyboard;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

class CustomKeyBinding extends KeyMapping {
    private final Key key;

    CustomKeyBinding(String description, int keyCode) {
        super(description, keyCode, KeyListener.Category);
        this.key = new Key(keyCode);
    }

    @Override
    public void setKey(InputConstants.Key input) {
        super.setKey(input);
        int keyCode = input.getValue();
        key.updateKeyCode(keyCode);
    }

    public Key getKey() {
        return key;
    }
}
