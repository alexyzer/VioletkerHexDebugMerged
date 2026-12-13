package gay.`object`.hexdebug.registry

import com.mojang.serialization.Codec
import gay.`object`.hexdebug.HexDebug
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

object HexDebugDataComponents {
    val REGISTRAR: DeferredRegister.DataComponents = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HexDebug.MODID)

    val THREAD_ID: DeferredHolder<DataComponentType<*>, DataComponentType<Int>> = REGISTRAR.registerComponentType("thread_id") { builder ->
        builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    }

    val STEP_MODE: DeferredHolder<DataComponentType<*>, DataComponentType<Int>> = REGISTRAR.registerComponentType("step_mode") { builder ->
        builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    }

    val DEBUGGER_NO_ICONS: DeferredHolder<DataComponentType<*>, DataComponentType<Boolean>> = REGISTRAR.registerComponentType("no_icons") { builder ->
        builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
    }
}
