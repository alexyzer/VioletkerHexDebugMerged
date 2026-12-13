package gay.`object`.hexdebug.networking

import dev.architectury.networking.NetworkManager.PacketContext
import dev.architectury.utils.Env
import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.networking.msg.HexDebugMessage
import gay.`object`.hexdebug.networking.msg.HexDebugMessageC2S
import gay.`object`.hexdebug.networking.msg.HexDebugMessageCompanion
import gay.`object`.hexdebug.networking.msg.HexDebugMessageS2C
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.api.distmarker.Dist
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext

object HexDebugNetworking {
    class HexDebugPayload<T : HexDebugMessage>(
        private val payloadType: CustomPacketPayload.Type<HexDebugPayload<T>>,
        val msg: T,
    ) : CustomPacketPayload {
        override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = payloadType
    }

    private val companions: List<HexDebugMessageCompanion<*>> by lazy {
        HexDebugMessageCompanion::class.sealedSubclasses.mapNotNull { it.objectInstance }
    }

    private val payloadTypes: Map<Class<out HexDebugMessage>, CustomPacketPayload.Type<HexDebugPayload<HexDebugMessage>>> by lazy {
        companions.associate { companion ->
            val id = companion.type.simpleName.lowercase()
            @Suppress("UNCHECKED_CAST")
            val type = CustomPacketPayload.Type<HexDebugPayload<HexDebugMessage>>(HexDebug.id(id))
            companion.type to type
        }
    }

    fun init() {
        // Payload registration is handled by RegisterPayloadHandlersEvent in HexDebugNeoForge
    }

    fun registerPayloads(event: RegisterPayloadHandlersEvent) {
        val registrar = event.registrar(HexDebug.MODID)
        for (companion in companions) {
            registerCompanion(registrar, companion)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : HexDebugMessage> registerCompanion(
        registrar: net.neoforged.neoforge.network.registration.PayloadRegistrar,
        companion: HexDebugMessageCompanion<T>,
    ) {
        val payloadType = payloadTypes.getValue(companion.type) as CustomPacketPayload.Type<HexDebugPayload<T>>
        val streamCodec: StreamCodec<RegistryFriendlyByteBuf, HexDebugPayload<T>> = StreamCodec.of(
            { buf: RegistryFriendlyByteBuf, payload: HexDebugPayload<T> ->
                with(companion) { payload.msg.encode(buf as FriendlyByteBuf) }
            },
            { buf: RegistryFriendlyByteBuf ->
                HexDebugPayload(payloadType, companion.decode(buf as FriendlyByteBuf))
            }
        )
        val handler = { payload: HexDebugPayload<T>, ctx: IPayloadContext ->
            val archCtx = ctx.asArchContext()
            companion.apply(payload.msg) { archCtx }
        }

        when {
            HexDebugMessageC2S::class.java.isAssignableFrom(companion.type) -> {
                registrar.playToServer(payloadType, streamCodec, handler)
            }
            HexDebugMessageS2C::class.java.isAssignableFrom(companion.type) -> {
                registrar.playToClient(payloadType, streamCodec, handler)
            }
            else -> {
                registrar.playBidirectional(payloadType, streamCodec, handler)
            }
        }
    }

    private fun <T : HexDebugMessage> toPayload(msg: T): HexDebugPayload<T> {
        @Suppress("UNCHECKED_CAST")
        val payloadType = payloadTypes.getValue(msg::class.java) as CustomPacketPayload.Type<HexDebugPayload<T>>
        return HexDebugPayload(payloadType, msg)
    }

    fun sendToServer(msg: HexDebugMessage) {
        PacketDistributor.sendToServer(toPayload(msg))
    }

    fun sendToPlayer(player: ServerPlayer, msg: HexDebugMessage) {
        PacketDistributor.sendToPlayer(player, toPayload(msg))
    }

    fun sendToPlayers(players: Iterable<ServerPlayer>, msg: HexDebugMessage) {
        val payload = toPayload(msg)
        players.forEach { PacketDistributor.sendToPlayer(it, payload) }
    }

    private fun IPayloadContext.asArchContext(): PacketContext = object : PacketContext {
        override fun getPlayer() = player()
        override fun queue(runnable: Runnable) {
            enqueueWork(runnable)
        }
        override fun getEnvironment() = if (flow().isClientbound) Env.CLIENT else Env.SERVER
        override fun registryAccess() = player().registryAccess()
        override fun getEnv() = if (flow().isClientbound) Dist.CLIENT else Dist.DEDICATED_SERVER
    }
}
