package gay.`object`.hexdebug.recipes

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import gay.`object`.hexdebug.registry.HexDebugItems
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.core.HolderLookup
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern

class FlyswatterQuenchingShapedRecipe(
    group: String,
    category: CraftingBookCategory,
    val recipePattern: ShapedRecipePattern,
    val resultStack: ItemStack,
    showNotification: Boolean,
) : ShapedRecipe(group, category, recipePattern, resultStack, showNotification) {
    override fun assemble(input: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        var original: ItemStack? = null
        for (i in 0 until input.size()) {
            val stack = input.getItem(i)
            if (stack.`is`(HexDebugItems.DEBUGGER.value) || stack.`is`(HexDebugItems.EVALUATOR.value)) {
                original = stack
                break
            }
        }

        return super.assemble(input, registries).also { result ->
            original?.let { result.applyComponents(it.componentsPatch) }
        }
    }

    override fun getSerializer(): RecipeSerializer<*> = HexDebugRecipeSerializers.FLYSWATTER_QUENCHING.value

    class Serializer : RecipeSerializer<FlyswatterQuenchingShapedRecipe> {
        override fun codec(): MapCodec<FlyswatterQuenchingShapedRecipe> = CODEC

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, FlyswatterQuenchingShapedRecipe> = STREAM_CODEC

        companion object {
            private val CATEGORY_STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, CraftingBookCategory> =
                ByteBufCodecs.VAR_INT.map({ CraftingBookCategory.entries[it] }, CraftingBookCategory::ordinal).cast()

            val CODEC: MapCodec<FlyswatterQuenchingShapedRecipe> = RecordCodecBuilder.mapCodec { instance ->
                instance.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
                    CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
                    ShapedRecipePattern.MAP_CODEC.forGetter(FlyswatterQuenchingShapedRecipe::recipePattern),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(FlyswatterQuenchingShapedRecipe::resultStack),
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification),
                ).apply(instance, ::FlyswatterQuenchingShapedRecipe)
            }

            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FlyswatterQuenchingShapedRecipe> = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ShapedRecipe::getGroup,
                CATEGORY_STREAM_CODEC, ShapedRecipe::category,
                ShapedRecipePattern.STREAM_CODEC, FlyswatterQuenchingShapedRecipe::recipePattern,
                ItemStack.STREAM_CODEC, FlyswatterQuenchingShapedRecipe::resultStack,
                ByteBufCodecs.BOOL, ShapedRecipe::showNotification,
                ::FlyswatterQuenchingShapedRecipe,
            )
        }
    }
}
