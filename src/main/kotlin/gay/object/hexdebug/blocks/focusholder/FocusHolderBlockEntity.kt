package gay.`object`.hexdebug.blocks.focusholder

import at.petrak.hexcasting.api.addldata.ADIotaHolder
import at.petrak.hexcasting.api.block.HexBlockEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.xplat.IXplatAbstractions
import gay.`object`.hexdebug.api.HexDebugTags
import gay.`object`.hexdebug.blocks.base.BaseContainer
import gay.`object`.hexdebug.blocks.base.ContainerSlotDelegate
import gay.`object`.hexdebug.registry.HexDebugBlockEntities
import gay.`object`.hexdebug.utils.isIotaHolder
import gay.`object`.hexdebug.utils.isNotEmpty
import gay.`object`.hexdebug.utils.setPropertyIfChanged
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.ContainerHelper
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.block.state.BlockState

class FocusHolderBlockEntity(pos: BlockPos, state: BlockState) :
    HexBlockEntity(HexDebugBlockEntities.FOCUS_HOLDER.value, pos, state),
    BaseContainer, ADIotaHolder
{
    override val stacks = BaseContainer.withSize(1)

    var iotaStack by ContainerSlotDelegate(0)

    private val iotaHolder get() = IXplatAbstractions.INSTANCE.findDataHolder(iotaStack)

    val analogOutputSignal get() = if (isEmpty) 0 else 15

    override fun loadModData(tag: CompoundTag, registries: HolderLookup.Provider) {
        stacks.clear() // without this, removing the item on the server doesn't remove it on the client
        ContainerHelper.loadAllItems(tag, stacks, registries)
    }

    override fun saveModData(tag: CompoundTag, registries: HolderLookup.Provider) {
        ContainerHelper.saveAllItems(tag, stacks, registries)
    }

    override fun collectImplicitComponents(builder: DataComponentMap.Builder) {
        super.collectImplicitComponents(builder)
        if (!isEmpty) {
            builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stacks))
        }
    }

    override fun applyImplicitComponents(componentInput: DataComponentInput) {
        super.applyImplicitComponents(componentInput)
        componentInput.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(stacks)
    }

    override fun readIota() = iotaHolder?.readIota()

    override fun writeIota(iota: Iota?, simulate: Boolean): Boolean {
        val success = iotaHolder?.writeIota(iota, simulate) ?: false
        if (!simulate && success) {
            sync() // sync container to clients, eg. to update scrying lens readout
        }
        return success
    }

    override fun writeable() = iotaHolder?.writeable() ?: false

    override fun setChanged() {
        super.setChanged()
        setPropertyIfChanged(FocusHolderBlock.HAS_ITEM, isNotEmpty)
    }

    override fun canPlaceItem(index: Int, stack: ItemStack): Boolean = isValidItem(stack)

    companion object {
        fun isValidItem(stack: ItemStack): Boolean =
            isIotaHolder(stack) && !stack.`is`(HexDebugTags.Items.FOCUS_HOLDER_BLACKLIST)
    }
}
