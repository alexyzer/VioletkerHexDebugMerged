package gay.`object`.hexdebug.items

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import at.petrak.hexcasting.api.utils.getList
import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.blocks.focusholder.FocusHolderBlockEntity
import gay.`object`.hexdebug.items.base.ItemPredicateProvider
import gay.`object`.hexdebug.items.base.ModelPredicateEntry
import gay.`object`.hexdebug.registry.HexDebugBlockEntities
import gay.`object`.hexdebug.utils.asItemPredicate
import gay.`object`.hexdebug.utils.isNotEmpty
import gay.`object`.hexdebug.utils.styledHoverName
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.block.Block

class FocusHolderBlockItem(block: Block, properties: Properties) :
    BlockItem(block, properties), IotaHolderItem, ItemPredicateProvider
{
    override fun readIota(stack: ItemStack): Iota? {
        val (iotaStack, iotaHolder) = stack.getIotaStack()
        return iotaHolder?.readIota(iotaStack)
    }

    override fun writeable(stack: ItemStack): Boolean {
        val (_, iotaHolder) = stack.getIotaStack()
        return iotaHolder?.writeable(stack) ?: false
    }

    override fun canWrite(stack: ItemStack, iota: Iota?): Boolean {
        val (iotaStack, iotaHolder) = stack.getIotaStack()
        return iotaHolder?.canWrite(iotaStack, iota) ?: false
    }

    override fun writeDatum(stack: ItemStack, iota: Iota?) {
        val (iotaStack, iotaHolder) = stack.getIotaStack()
        if (iotaHolder != null) {
            iotaHolder.writeDatum(iotaStack, iota)
            stack.setIotaStack(iotaStack)
        }
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        isAdvanced: TooltipFlag
    ) {
        val (iotaStack, iotaHolder) = stack.getIotaStack()
        if (iotaHolder != null) {
            tooltipComponents += "hexdebug.tooltip.focus_holder.item".asTranslatedComponent(iotaStack.styledHoverName)
            IotaHolderItem.appendHoverText(iotaHolder, iotaStack, tooltipComponents, isAdvanced)
        }
    }

    override fun getModelPredicates() = listOf(
        ModelPredicateEntry(HAS_ITEM) { stack, _, _, _ ->
            stack.hasIotaStack.asItemPredicate
        },
    )

    // bundle behaviour

    override fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player): Boolean {
        val other = slot.item
        if (action != ClickAction.SECONDARY || stack.count != 1 || other.count > 1) return false

        if (other.isEmpty) {
            val (iotaStack, _) = stack.getIotaStack()
            if (iotaStack.isNotEmpty) {
                stack.setIotaStack(slot.safeInsert(iotaStack))
            }
        } else if (FocusHolderBlockEntity.isValidItem(other) && !stack.hasIotaStack) {
            stack.setIotaStack(slot.safeTake(1, 1, player))
        }

        return true
    }

    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess
    ): Boolean {
        if (
            action != ClickAction.SECONDARY
            || stack.count != 1
            || other.count > 1
            || !slot.allowModification(player)
        ) return false

        if (other.isEmpty) {
            val (iotaStack, _) = stack.getIotaStack()
            if (iotaStack.isNotEmpty) {
                access.set(iotaStack)
                stack.setIotaStack(ItemStack.EMPTY)
            }
        } else if (FocusHolderBlockEntity.isValidItem(other) && !stack.hasIotaStack) {
            stack.setIotaStack(other)
            other.shrink(1)
        }

        return true
    }

    companion object {
        val HAS_ITEM = HexDebug.id("has_item")

        val ItemStack.hasIotaStack get() = get(DataComponents.CONTAINER)?.nonEmptyItems()?.any() == true

        fun ItemStack.getIotaStack(): Pair<ItemStack, IotaHolderItem?> {
            val iotaStack = get(DataComponents.CONTAINER)?.copyOne() ?: ItemStack.EMPTY
            return Pair(iotaStack, iotaStack.item as? IotaHolderItem)
        }

        fun ItemStack.setIotaStack(iotaStack: ItemStack): ItemStack {
            if (iotaStack.isEmpty) {
                remove(DataComponents.CONTAINER)
            } else {
                set(DataComponents.CONTAINER, ItemContainerContents.fromItems(listOf(iotaStack)))
            }
            return this
        }
    }
}
