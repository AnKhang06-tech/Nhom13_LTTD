package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R
import java.util.Locale

data class DishDetailModel(
    val id: String,
    val name: String,
    val tag: String,
    val goalCategory: String, // "Tăng cân", "Giảm cân", "Tăng cơ", "Cân bằng", "Ăn chay"
    val mealType: String,     // "Món chính", "Salad"
    val kcal: Int,
    val protein: Int,
    val carb: Int,
    val fat: Int,
    val price: Int,
    val rating: String,
    val description: String,
    val ingredients: String,
    val allergyNote: String,
    val imageRes: Int,
    val tagStyle: TagStyle = TagStyle.GREEN
) {
    fun formattedPrice(): String = String.format(Locale.US, "%,dđ", price).replace(',', '.')
    fun toFoodItem(): FoodItem = FoodItem(
        name = name,
        tag = tag,
        macro = "$kcal kcal • ${protein}g protein",
        price = formattedPrice(),
        imageRes = imageRes,
        tagStyle = tagStyle
    )
}

data class CartEntry(
    val dish: DishDetailModel,
    var quantity: Int = 1,
    val portionOption: String = "Tiêu chuẩn",
    val extraPrice: Int = 0,
    val deliveryDate: String = "11/10/2026",
    val deliverySlot: String = "11:30 – 11:45"
) {
    fun unitPrice(): Int = dish.price + extraPrice
    fun totalPrice(): Int = unitPrice() * quantity
}

data class CustomerOrder(
    val orderCode: String,
    val dateTime: String,
    val deliverySlot: String,
    val status: String, // "Đang chế biến", "Đã giao thành công", "Đã hủy"
    val itemsSummary: String,
    val totalAmount: Int,
    val address: String,
    val paymentMethod: String
)

object CustomerStore {
    val allDishes = listOf(
        DishDetailModel(
            id = "D01",
            name = "Cơm gà sả gạo lứt",
            tag = "Bán chạy",
            goalCategory = "Tăng cơ",
            mealType = "Món chính",
            kcal = 520,
            protein = 38,
            carb = 52,
            fat = 18,
            price = 69000,
            rating = "4,9 (128)",
            description = "Gà ướp sả nướng thơm, gạo lứt dẻo và rau củ hấp tươi. Một bữa trưa đủ vị, nhẹ nhàng và tiện lợi.",
            ingredients = "Gà 150g, gạo lứt, bông cải, cà rốt, dưa leo, sả.",
            allergyNote = "Có đậu nành trong sốt. Không thêm đậu phộng.",
            imageRes = R.drawable.dish_1,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D02",
            name = "Cơm cá hồi rau xanh",
            tag = "Giàu omega-3",
            goalCategory = "Tăng cơ",
            mealType = "Món chính",
            kcal = 560,
            protein = 35,
            carb = 48,
            fat = 22,
            price = 89000,
            rating = "4,9 (96)",
            description = "Phi lê cá hồi áp chảo giữ trọn vị ngọt tự nhiên, ăn kèm gạo lứt đỏ và măng tây xanh giòn.",
            ingredients = "Cá hồi 140g, gạo lứt đỏ, măng tây, bông cải xanh, dầu ô liu.",
            allergyNote = "Chứa hải sản (cá hồi).",
            imageRes = R.drawable.dish_2,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D03",
            name = "Đậu hũ nấm gạo lứt",
            tag = "Ăn chay",
            goalCategory = "Ăn chay",
            mealType = "Món chính",
            kcal = 430,
            protein = 22,
            carb = 54,
            fat = 14,
            price = 59000,
            rating = "4,8 (74)",
            description = "Đậu hũ non áp chảo sốt nấm đông cô thanh đạm, bổ sung đạm thực vật lành mạnh cho bữa trưa.",
            ingredients = "Đậu hũ non 160g, nấm đông cô, nấm đùi gà, gạo lứt, cải thìa.",
            allergyNote = "Có đậu nành. Thuần chay 100%.",
            imageRes = R.drawable.dish_4,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D04",
            name = "Bò xào rau củ",
            tag = "Giàu protein",
            goalCategory = "Tăng cơ",
            mealType = "Món chính",
            kcal = 540,
            protein = 36,
            carb = 46,
            fat = 19,
            price = 79000,
            rating = "4,8 (112)",
            description = "Thăn bò mềm xào lửa lớn cùng ớt chuông, bông cải và gạo lứt giúp phục hồi cơ bắp sau tập.",
            ingredients = "Thăn bò 140g, ớt chuông, hành tây, bông cải, gạo lứt.",
            allergyNote = "Không chứa đậu phộng và hải sản.",
            imageRes = R.drawable.dish_3,
            tagStyle = TagStyle.ORANGE
        ),
        DishDetailModel(
            id = "D05",
            name = "Trứng & khoai lang",
            tag = "Cân bằng",
            goalCategory = "Giảm cân",
            mealType = "Món chính",
            kcal = 380,
            protein = 20,
            carb = 45,
            fat = 12,
            price = 49000,
            rating = "4,7 (65)",
            description = "Khoai lang mật hấp dẻo kết hợp trứng luộc lòng đào và rau xanh hữu cơ ít calo.",
            ingredients = "Khoai lang 180g, 2 trứng gà ta, xà lách, cà chua bi.",
            allergyNote = "Chứa trứng.",
            imageRes = R.drawable.dish_1,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D06",
            name = "Salad tôm bơ",
            tag = "Ít tinh bột",
            goalCategory = "Giảm cân",
            mealType = "Salad",
            kcal = 410,
            protein = 29,
            carb = 18,
            fat = 24,
            price = 79000,
            rating = "4,9 (140)",
            description = "Tôm sú hấp tươi trộn cùng bơ sáp béo ngậy, xà lách thủy canh và sốt chanh dây thanh mát.",
            ingredients = "Tôm sú 130g, bơ sáp, xà lách, dưa leo, sốt chanh dây.",
            allergyNote = "Chứa hải sản (tôm).",
            imageRes = R.drawable.dish_2,
            tagStyle = TagStyle.GREEN
        )
    )

    val cartItems = mutableListOf(
        CartEntry(allDishes[0], quantity = 2),
        CartEntry(allDishes[2], quantity = 1)
    )

    val orders = mutableListOf(
        CustomerOrder(
            orderCode = "#NM10248",
            dateTime = "11/10/2026 • 10:15",
            deliverySlot = "11:30–11:45",
            status = "Đang chế biến",
            itemsSummary = "2 × Cơm gà sả gạo lứt\n1 × Đậu hũ nấm gạo lứt",
            totalAmount = 192000,
            address = "28 Nguyễn Thị Minh Khai, Đa Kao, Quận 1",
            paymentMethod = "Tiền mặt khi nhận hàng"
        ),
        CustomerOrder(
            orderCode = "#NM10201",
            dateTime = "10/10/2026 • 11:30",
            deliverySlot = "11:30–11:45",
            status = "Đã giao thành công",
            itemsSummary = "2 × Cơm gà sả gạo lứt\n1 × Đậu hũ nấm gạo lứt",
            totalAmount = 192000,
            address = "28 Nguyễn Thị Minh Khai, Đa Kao, Quận 1",
            paymentMethod = "Tiền mặt khi nhận hàng"
        )
    )

    var userName = "Nguyễn Quang Nhật"
    var userPhone = "0901 234 567"
    var userEmail = "quangnhat123@gmail.com"
    var userBirthday = "18/06/1998"
    var userGender = "Nam"
    var userGoal = "Tăng cơ • Giàu protein"
    var userAddressTitle = "Nhà riêng"
    var userAddressDetail = "28 Nguyễn Thị Minh Khai, P. Đa Kao, Quận 1, TP. Hồ Chí Minh"

    fun addDishToCart(
        dish: DishDetailModel,
        portion: String = "Tiêu chuẩn",
        extraPrice: Int = 0,
        date: String = "11/10/2026",
        slot: String = "11:30 – 11:45"
    ) {
        val existing = cartItems.find {
            it.dish.id == dish.id && it.portionOption == portion && it.deliverySlot == slot
        }
        if (existing != null) {
            existing.quantity += 1
        } else {
            cartItems.add(CartEntry(dish, 1, portion, extraPrice, date, slot))
        }
    }

    fun cartTotalCount(): Int = cartItems.sumOf { it.quantity }

    fun formatMoney(amount: Int): String = String.format(Locale.US, "%,dđ", amount).replace(',', '.')
}