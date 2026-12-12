package com.example.baitapcuoiky.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.ui.customer.DishDetailModel
import com.example.baitapcuoiky.ui.customer.FoodItem
import com.example.baitapcuoiky.ui.customer.TagStyle

@Entity(tableName = "dishes")
data class DishEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tag: String,
    val goalCategory: String,
    val mealType: String,
    val kcal: Int,
    val protein: Int,
    val carb: Int,
    val fat: Int,
    val price: Int,
    val rating: String,
    val description: String,
    val ingredients: String,
    val allergyNote: String,
    val imageName: String = "dish_1",
    val tagStyleName: String = "GREEN"
) {
    fun formattedPrice(): String = CustomerStore.formatMoney(price)

    fun resolvedImageRes(): Int = resolveDishImageRes(imageName)

    fun toFoodItem(): FoodItem = FoodItem(
        name = name,
        tag = tag,
        macro = "$kcal kcal • ${protein}g protein",
        price = formattedPrice(),
        imageRes = resolvedImageRes(),
        tagStyle = try {
            TagStyle.valueOf(tagStyleName)
        } catch (_: Exception) {
            TagStyle.GREEN
        }
    )
}

fun resolveDishImageRes(imageName: String): Int = when (imageName) {
    "dish_1" -> R.drawable.dish_1
    "dish_2" -> R.drawable.dish_2
    "dish_3" -> R.drawable.dish_3
    "dish_4" -> R.drawable.dish_4
    else -> R.drawable.dish_1
}

fun resolveDishImageName(imageRes: Int): String = when (imageRes) {
    R.drawable.dish_1 -> "dish_1"
    R.drawable.dish_2 -> "dish_2"
    R.drawable.dish_3 -> "dish_3"
    R.drawable.dish_4 -> "dish_4"
    else -> "dish_1"
}

fun DishEntity.toDishDetailModel(): DishDetailModel {
    val style = try {
        TagStyle.valueOf(tagStyleName)
    } catch (_: Exception) {
        TagStyle.GREEN
    }
    return DishDetailModel(
        id = id,
        name = name,
        tag = tag,
        goalCategory = goalCategory,
        mealType = mealType,
        kcal = kcal,
        protein = protein,
        carb = carb,
        fat = fat,
        price = price,
        rating = rating,
        description = description,
        ingredients = ingredients,
        allergyNote = allergyNote,
        imageRes = resolveDishImageRes(imageName),
        tagStyle = style
    )
}

fun DishDetailModel.toEntity(): DishEntity {
    return DishEntity(
        id = id,
        name = name,
        tag = tag,
        goalCategory = goalCategory,
        mealType = mealType,
        kcal = kcal,
        protein = protein,
        carb = carb,
        fat = fat,
        price = price,
        rating = rating,
        description = description,
        ingredients = ingredients,
        allergyNote = allergyNote,
        imageName = resolveDishImageName(imageRes),
        tagStyleName = tagStyle.name
    )
}
