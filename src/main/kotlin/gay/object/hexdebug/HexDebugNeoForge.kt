package gay.`object`.hexdebug

import gay.`object`.hexdebug.gui.splicing.SplicingTableScreen
import gay.`object`.hexdebug.networking.HexDebugNetworking
import gay.`object`.hexdebug.registry.*
import gay.`object`.hexdebug.resources.splicing.SplicingTableIotasResourceReloadListener
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.registries.RegisterEvent

private val pendingRegistrars = mutableListOf<HexDebugRegistrar<*>>()

fun initRegistries(vararg registrars: HexDebugRegistrar<*>) {
    pendingRegistrars.addAll(registrars)
}

@Mod(HexDebug.MODID)
class HexDebugNeoForge(modBus: IEventBus, modContainer: ModContainer) {
    init {
        HexDebugDataComponents.REGISTRAR.register(modBus)

        HexDebug.init()
        HexDebug.initServer()

        modBus.addListener<RegisterEvent> { event ->
            for (registrar in pendingRegistrars) {
                if (event.registryKey == registrar.registryKey) {
                    registrar.init { id, value ->
                        @Suppress("UNCHECKED_CAST")
                        event.register(registrar.registryKey as net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<Any>>, id) { value }
                    }
                }
            }
        }

        modBus.addListener<RegisterPayloadHandlersEvent> { event ->
            HexDebugNetworking.registerPayloads(event)
        }

        modBus.addListener<RegisterCapabilitiesEvent> { event ->
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                HexDebugBlockEntities.FOCUS_HOLDER.value,
            ) { be, _ -> InvWrapper(be) }

            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                HexDebugBlockEntities.SPLICING_TABLE.value,
            ) { be, _ -> InvWrapper(be) }
        }

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener<FMLClientSetupEvent> { event ->
                event.enqueueWork {
                    HexDebugClient.init()
                }
            }

            modBus.addListener<RegisterMenuScreensEvent> { event ->
                event.register(HexDebugMenus.SPLICING_TABLE.value, ::SplicingTableScreen)
            }

            modBus.addListener<RegisterClientReloadListenersEvent> { event ->
                event.registerReloadListener(SplicingTableIotasResourceReloadListener)
            }

            modContainer.registerExtensionPoint(
                IConfigScreenFactory::class.java,
                IConfigScreenFactory { _, parent -> HexDebugClient.getConfigScreen(parent) }
            )
        }
    }
}
