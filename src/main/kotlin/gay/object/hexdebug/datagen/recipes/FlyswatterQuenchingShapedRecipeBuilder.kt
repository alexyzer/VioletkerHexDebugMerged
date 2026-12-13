package gay.`object`.hexdebug.datagen.recipes

import gay.`object`.hexdebug.recipes.FlyswatterQuenchingShapedRecipe
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.conditions.ICondition

class FlyswatterQuenchingShapedRecipeBuilder(
    category: RecipeCategory,
    result: ItemLike,
    count: Int = 1,
) : ShapedRecipeBuilder(category, result, count) {
    override fun save(recipeOutput: RecipeOutput, id: ResourceLocation) {
        val wrapped = object : RecipeOutput {
            override fun accept(
                recipeId: ResourceLocation,
                recipe: Recipe<*>,
                advancement: AdvancementHolder?,
                vararg conditions: ICondition,
            ) {
                if (recipe is ShapedRecipe) {
                    val custom = FlyswatterQuenchingShapedRecipe(
                        group = recipe.group,
                        category = recipe.category(),
                        recipePattern = recipe.pattern,
                        resultStack = recipe.getResultItem(null),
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
