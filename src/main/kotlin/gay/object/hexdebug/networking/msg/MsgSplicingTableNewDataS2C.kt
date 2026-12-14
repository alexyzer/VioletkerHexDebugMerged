package gay.`object`.hexdebug.networking.msg

import at.petrak.hexcasting.api.casting.iota.IotaType
import gay.`object`.hexdebug.api.splicing.SplicingTableIotaClientView
import gay.`object`.hexdebug.splicing.Selection
import gay.`object`.hexdebug.splicing.SplicingTableClientView
import gay.`object`.hexdebug.splicing.readSelection
import gay.`object`.hexdebug.splicing.writeSelection
import net.minecraft.core.RegistryAccess
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.network.connection.ConnectionType
import net.neoforged.neoforge.server.ServerLifecycleHooks

/** The result of running a splicing table action on the server. */
data class MsgSplicingTableNewDataS2C(
    val data: SplicingTableClientView,
    // these are sent in the container data, but we also need to send them in this packet to avoid weird flickering
    val selection: Selection?,
    val viewStartIndex: Int,
) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgSplicingTableNewDataS2C> {
        override val type = MsgSplicingTableNewDataS2C::class.java

        override fun decode(buf: FriendlyByteBuf) = MsgSplicingTableNewDataS2C(
            data = SplicingTableClientView(
                list = buf.readNullable {
                    buf.readList {
                        SplicingTableIotaClientView(
                            run {
                                val registry = ServerLifecycleHooks.getCurrentServer()!!.registryAccess()
                                val registryFriendlyBuf = RegistryFriendlyByteBuf(buf, registry, ConnectionType.NEOFORGE)
                                IotaType.TYPED_STREAM_CODEC.decode(registryFriendlyBuf)
                            },
                            Component.Serializer.fromJson(buf.readUtf(), RegistryAccess.EMPTY) ?: Component.empty(),
                            buf.readUtf(),
                            buf.readInt(),
                            buf.readInt(),
                        )
                    }
                },
                clipboard = buf.readNbt(),
                isListWritable = buf.readBoolean(),
                isClipboardWritable = buf.readBoolean(),
                isEnlightened = buf.readBoolean(),
                hasHex = buf.readBoolean(),
                undoSize = buf.readInt(),
                undoIndex = buf.readInt(),
            ),
            selection = buf.readSelection(),
            viewStartIndex = buf.readInt(),
        )

        override fun MsgSplicingTableNewDataS2C.encode(buf: FriendlyByteBuf) {
            data.apply {
                buf.writeNullable(list) { _, list ->
                    buf.writeCollection(list) { _, it ->
                        val registry = ServerLifecycleHooks.getCurrentServer()!!.registryAccess()
                        val registryFriendlyBuf = RegistryFriendlyByteBuf(buf, registry, ConnectionType.NEOFORGE)
                        IotaType.TYPED_STREAM_CODEC.encode(registryFriendlyBuf, it.iota)
                        buf.writeUtf(Component.Serializer.toJson(it.display, RegistryAccess.EMPTY))
                        buf.writeUtf(it.hexpatternSource)
                        buf.writeInt(it.index)
                        buf.writeInt(it.depth)
                    }
                }
                buf.writeNbt(clipboard)
                buf.writeBoolean(isListWritable)
                buf.writeBoolean(isClipboardWritable)
                buf.writeBoolean(isEnlightened)
                buf.writeBoolean(hasHex)
                buf.writeInt(undoSize)
                buf.writeInt(undoIndex)
                buf.writeSelection(selection)
                buf.writeInt(viewStartIndex)
            }
        }
    }
}
