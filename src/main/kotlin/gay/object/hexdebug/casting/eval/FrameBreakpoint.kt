package gay.`object`.hexdebug.casting.eval

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel

data class FrameBreakpoint(val stopBefore: Boolean, val isFatal: Boolean = false) : ContinuationFrame {
    override fun breakDownwards(stack: TreeList<Iota>) = false to stack

    override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM) = CastResult(
        NullIota(),
        continuation,
        null,
        listOf(),
        ResolvedPatternType.EVALUATED,
        HexEvalSounds.NOTHING.get(),
    )

    override fun size() = 0

    override val type = TYPE

    companion object {
        @JvmField
        val TYPE = object : ContinuationFrame.Type<FrameBreakpoint> {
            private val CODEC: MapCodec<FrameBreakpoint> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.BOOL.fieldOf("stopBefore").forGetter(FrameBreakpoint::stopBefore),
                    Codec.BOOL.fieldOf("isFatal").forGetter(FrameBreakpoint::isFatal),
                ).apply(instance, ::FrameBreakpoint)
            }

            private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FrameBreakpoint> = StreamCodec.composite(
                ByteBufCodecs.BOOL, FrameBreakpoint::stopBefore,
                ByteBufCodecs.BOOL, FrameBreakpoint::isFatal,
                ::FrameBreakpoint,
            )

            override fun codec() = CODEC

            override fun streamCodec() = STREAM_CODEC
        }

        fun fatal() = FrameBreakpoint(stopBefore = true, isFatal = true)
    }
}
