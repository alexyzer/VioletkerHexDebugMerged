package gay.`object`.hexdebug.datagen.recipes

import gay.`object`.hexdebug.recipes.FocusHolderFillingShapedRecipe
import gay.`object`.hexdebug.registry.HexDebugBlocks
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.conditions.ICondition

class FocusHolderFillingShapedRecipeBuilder(
    category: RecipeCategory,
    result: ItemLike,
    private val resultInner: ItemLike,
    count: Int = 1,
) : ShapedRecipeBuilder(category, result, count) {
    override fun save(recipeOutput: RecipeOutput, id: ResourceLocation) {
        if (result !== HexDebugBlocks.FOCUS_HOLDER.item) {
            throw IllegalStateException("Expected result item to be ${HexDebugBlocks.FOCUS_HOLDER.id} but got $result")
        }
        val wrapped = object : RecipeOutput {
            override fun accept(
                recipeId: ResourceLocation,
                recipe: Recipe<*>,
                advancement: AdvancementHolder?,
                vararg conditions: ICondition,
            ) {
                if (recipe is ShapedRecipe) {
                    val custom = FocusHolderFillingShapedRecipe(
                        group = recipe.group,
                        category = recipe.category(),
                        recipePattern = recipe.pattern,
                        resultInner = ItemStack(resultInner),
                        showNotification = recipe.showNotification(),
                    )
                    recipeOutput.accept(recipeId, custom, advancement, *conditions)
                } else {
                    recipeOutput.accept(recipeId, recipe, advancement, *conditions)
                }
            }

            override fun advancement() = recipeOutput.advancement()
        }
        super.save(wrapped, id)
    }
}
