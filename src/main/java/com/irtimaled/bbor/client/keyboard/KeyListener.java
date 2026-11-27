package com.irtimaled.bbor.client.keyboard;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import java.util.Set;

public class KeyListener {
    private static final Minecraft minecraft = Minecraft.getInstance();
    private static final Set<Key> keys = new HashSet<>();
    private static final Set<CustomKeyBinding> keyBindings = new HashSet<>();
    public static final String Category = "Bounding Box Outline Reloaded";

    public static Key register(String description, String keyName) {
        InputConstants.Key input = InputConstants.getKey(keyName);
        CustomKeyBinding keyBinding = (CustomKeyBinding) KeyBindingHelper.registerKeyBinding(new CustomKeyBinding(description, input.getValue()));
        keyBindings.add(keyBinding);

        Key key = keyBinding.getKey();
        keys.add(key);
        return key;
    }

    public static boolean onKeyEvent(long windowHandle, int keyCode, int scanCode, int action, int modifiers) {
        return minecraft.screen == null &&
                keyCode != -1 &&
                !InputConstants.isKeyDown(windowHandle, 292) &&
                handleKeyEvent(keyCode, action > 0);
    }

    private static boolean handleKeyEvent(int keyCode, boolean isPressed) {
        for (Key key : keys) {
            if (key.handleKeyEvent(keyCode, isPressed)) {
                return true;
            }
        }
        return false;
    }

    public static KeyMapping[] keyBindings() {
        return keyBindings.toArray(new KeyMapping[0]);
    }
}
