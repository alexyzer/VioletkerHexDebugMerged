@file:JvmName("HexDebugClientAbstractions")
@file:Suppress("UNUSED_PARAMETER")

package gay.`object`.hexdebug

import dev.architectury.platform.Platform
import miyucomics.hexical.features.telepathy.KeyPressedPayload
import miyucomics.hexical.features.telepathy.KeyReleasedPayload
import miyucomics.hexical.inits.HexicalKeybinds
import net.minecraft.client.Minecraft
import net.neoforged.neoforge.network.PacketDistributor

fun sendHexicalKeyEvent(client: Minecraft, keyCode: Int, scanCode: Int, isPressed: Boolean) {
    if (Platform.isModLoaded("hexical")) {
        HexicalKeyEventBridge.send(client, keyCode, scanCode, isPressed)
    }
}

private object HexicalKeyEventBridge {
    fun send(client: Minecraft, keyCode: Int, scanCode: Int, isPressed: Boolean) {
        val keys = listOf(
            client.options.keyUp, client.options.keyLeft, client.options.keyRight,
            client.options.keyDown, client.options.keyJump, client.options.keyShift,
            client.options.keyUse, client.options.keyAttack, client.options.keySprint,
            HexicalKeybinds.TELEPATHY_KEYBIND, HexicalKeybinds.EVOKE_KEYBIND,
            HexicalKeybinds.GAUNLET_KEYBIND
        )
        for (key in keys) {
            if (key.matches(keyCode, scanCode)) {
                val payload = if (isPressed) KeyPressedPayload(key.name) else KeyReleasedPayload(key.name)
                PacketDistributor.sendToServer(payload)
            }
        }
    }
}
