package gay.`object`.hexdebug.recipes

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.hasIotaStack
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.setIotaStack
import gay.`object`.hexdebug.registry.HexDebugBlocks
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.level.Level

class FocusHolderFillingShapedRecipe(
    group: String,
    category: CraftingBookCategory,
    val recipePattern: ShapedRecipePattern,
    val resultInner: ItemStack,
    showNotification: Boolean,
) : ShapedRecipe(
    group,
    category,
    recipePattern,
    ItemStack(HexDebugBlocks.FOCUS_HOLDER.item).setIotaStack(resultInner),
    showNotification,
) {
    override fun matches(input: CraftingInput, level: Level): Boolean {
        if (!super.matches(input, level)) return false
        for (i in 0 until input.size()) {
            val ingredient = input.getItem(i)
            // don't allow filling a holder that's already filled
            if (ingredient.`is`(HexDebugBlocks.FOCUS_HOLDER.item) && ingredient.hasIotaStack) {
                return false
            }
        }
        return true
    }

    override fun getSerializer(): RecipeSerializer<*> = HexDebugRecipeSerializers.FOCUS_HOLDER_FILLING_SHAPED.value

    class Serializer : RecipeSerializer<FocusHolderFillingShapedRecipe> {
        override fun codec(): MapCodec<FocusHolderFillingShapedRecipe> = CODEC

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, FocusHolderFillingShapedRecipe> = STREAM_CODEC

        companion object {
            private val CATEGORY_STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, CraftingBookCategory> =
                ByteBufCodecs.VAR_INT.map({ CraftingBookCategory.entries[it] }, CraftingBookCategory::ordinal).cast()

            val CODEC: MapCodec<FocusHolderFillingShapedRecipe> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
                    CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
                    ShapedRecipePattern.MAP_CODEC.forGetter(FocusHolderFillingShapedRecipe::recipePattern),
                    ItemStack.STRICT_CODEC.fieldOf("result_inner").forGetter(FocusHolderFillingShapedRecipe::resultInner),
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification),
                ).apply(instance, ::FocusHolderFillingShapedRecipe)
            }

            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FocusHolderFillingShapedRecipe> = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ShapedRecipe::getGroup,
                CATEGORY_STREAM_CODEC, ShapedRecipe::category,
                ShapedRecipePattern.STREAM_CODEC, FocusHolderFillingShapedRecipe::recipePattern,
                ItemStack.STREAM_CODEC, FocusHolderFillingShapedRecipe::resultInner,
                ByteBufCodecs.BOOL, ShapedRecipe::showNotification,
                ::FocusHolderFillingShapedRecipe,
            )
        }
    }
}
