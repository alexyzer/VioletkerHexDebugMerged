package gay.`object`.hexdebug.gui.splicing.renderers
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import gay.`object`.hexdebug.api.client.splicing.SplicingTableIotaRenderer
import gay.`object`.hexdebug.api.client.splicing.SplicingTableIotaRendererParser
import gay.`object`.hexdebug.api.client.splicing.SplicingTableIotaRendererProvider
import gay.`object`.hexdebug.api.client.splicing.SplicingTableIotaRenderers
import gay.`object`.hexdebug.api.splicing.SplicingTableIotaClientView
import gay.`object`.hexdebug.utils.getAsNbtPath
import gay.`object`.hexdebug.utils.getOrNull
import net.minecraft.commands.arguments.NbtPathArgument.NbtPath
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps

class SubIotaRendererProvider(private val path: NbtPath) : SplicingTableIotaRendererProvider {
    override fun createRenderer(
        type: IotaType<*>,
        iotaView: SplicingTableIotaClientView,
        x: Int,
        y: Int
    ): SplicingTableIotaRenderer? {
        val nbtData = (iotaView.iota.type.codec() as MapCodec<Iota>)
            .encode(iotaView.iota, NbtOps.INSTANCE, NbtOps.INSTANCE.mapBuilder())
            .build(NbtOps.INSTANCE.empty())
            .orThrow

        val subIotaTag = path.getOrNull(nbtData)?.first() as? CompoundTag ?: return null
        val subIota = (IotaType.TYPED_CODEC as Codec<Iota>)
            .decode(NbtOps.INSTANCE, subIotaTag)
            .result()
            .map{it.first}
            .orElse(null) ?: return null

        val provider = SplicingTableIotaRenderers.getProvider(subIota.type) ?: return null
        val subIotaView = SplicingTableIotaClientView.subIota(subIota)
        return provider.createRenderer(subIota.type, subIotaView, x, y)
    }

    companion object {
        val PARSER = SplicingTableIotaRendererParser<SubIotaRendererProvider> { _, jsonObject, _ ->
            SubIotaRendererProvider(path = jsonObject.getAsNbtPath("path"))
        }
    }
}
