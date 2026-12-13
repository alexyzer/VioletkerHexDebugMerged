package gay.`object`.hexdebug.networking.msg

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.FriendlyByteBuf

/**
 * Similar to [at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C], but is only applied if holding an Evaluator.
 * This avoids interfering with other staves' client view when stepping through a debug session.
 */
data class MsgEvaluatorClientInfoS2C(val threadId: Int?, val info: ExecutionClientView) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgEvaluatorClientInfoS2C> {
        override val type = MsgEvaluatorClientInfoS2C::class.java

        private fun readIota(buf: FriendlyByteBuf): Iota? =
            buf.readNbt()?.let { IotaType.TYPED_CODEC.parse(NbtOps.INSTANCE, it).result().orElse(null) }

        private fun writeIota(buf: FriendlyByteBuf, iota: Iota) {
            val tag = IotaType.TYPED_CODEC.encodeStart(NbtOps.INSTANCE, iota).result().orElse(null) as? CompoundTag
            buf.writeNbt(tag)
        }

        override fun decode(buf: FriendlyByteBuf) = MsgEvaluatorClientInfoS2C(
            threadId = buf.readNullable(FriendlyByteBuf::readInt),
            info = ExecutionClientView(
                isStackClear = buf.readBoolean(),
                resolutionType = buf.readEnum(ResolvedPatternType::class.java),
                stackDescs = buf.readList(::readIota).filterNotNull(),
                ravenmind = buf.readNullable(::readIota),
            ),
        )

        override fun MsgEvaluatorClientInfoS2C.encode(buf: FriendlyByteBuf) {
            buf.writeNullable(threadId, FriendlyByteBuf::writeInt)
            info.apply {
                buf.writeBoolean(isStackClear)
                buf.writeEnum(resolutionType)
                buf.writeCollection(stackDescs, ::writeIota)
                buf.writeNullable(ravenmind, ::writeIota)
            }
        }
    }
}
