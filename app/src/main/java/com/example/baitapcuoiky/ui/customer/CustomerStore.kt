package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DishDetailModel(
    val id: String,
    val name: String,
    val tag: String,
    val goalCategory: String, // "Tăng cân", "Giảm cân", "Tăng cơ", "Cân bằng", "Ăn chay"
    val mealType: String,     // "Món chính", "Salad", "Đồ uống"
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
    val status: String, // "Chờ chế biến", "Đang chế biến", "Chờ giao hàng", "Đang giao", "Đã giao thành công", "Đã hủy"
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
            ingredients = "Ức gà 150g, gạo lứt, bông cải, cà rốt, dưa leo, sả.",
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
            tag = "Ít calo",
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
        ),
        DishDetailModel(
            id = "D07",
            name = "Ức gà áp chảo sốt nấm",
            tag = "Eat Clean",
            goalCategory = "Cân bằng",
            mealType = "Món chính",
            kcal = 460,
            protein = 34,
            carb = 42,
            fat = 15,
            price = 65000,
            rating = "4,8 (89)",
            description = "Ức gà mềm mọng sốt kem nấm ít béo ăn cùng bắp non, đậu que và cơm gạo lứt.",
            ingredients = "Ức gà 150g, nấm mỡ, bắp non, đậu que, gạo lứt.",
            allergyNote = "Có ít sữa tươi trong sốt nấm.",
            imageRes = R.drawable.dish_1,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D08",
            name = "Salad quinoa bơ trứng",
            tag = "Thanh đạm",
            goalCategory = "Cân bằng",
            mealType = "Salad",
            kcal = 420,
            protein = 19,
            carb = 44,
            fat = 18,
            price = 62000,
            rating = "4,8 (58)",
            description = "Hạt diêm mạch giàu chất xơ phối hợp bơ sáp, trứng gà luộc và rau mầm hữu cơ.",
            ingredients = "Hạt quinoa 120g, bơ sáp, trứng gà, cải bó xôi, dầu ô liu.",
            allergyNote = "Chứa trứng.",
            imageRes = R.drawable.dish_4,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D09",
            name = "Bò lúc lắc khoai tây & cơm lứt",
            tag = "Năng lượng cao",
            goalCategory = "Tăng cân",
            mealType = "Món chính",
            kcal = 720,
            protein = 42,
            carb = 76,
            fat = 26,
            price = 89000,
            rating = "4,9 (104)",
            description = "Phần ăn giàu năng lượng với thăn bò lúc lắc, khoai tây bi nướng bơ và cơm gạo lứt dẻo.",
            ingredients = "Thăn bò 170g, khoai tây bi, cơm gạo lứt 200g, ớt chuông, bơ lạt.",
            allergyNote = "Không chứa đậu phộng.",
            imageRes = R.drawable.dish_3,
            tagStyle = TagStyle.ORANGE
        ),
        DishDetailModel(
            id = "D10",
            name = "Cá hồi sốt teriyaki & mì udon",
            tag = "Tăng cân lành mạnh",
            goalCategory = "Tăng cân",
            mealType = "Món chính",
            kcal = 690,
            protein = 36,
            carb = 82,
            fat = 24,
            price = 95000,
            rating = "4,9 (77)",
            description = "Mì udon Nhật dai mềm kết hợp phi lê cá hồi sốt teriyaki đậm vị giúp tăng cân sạch.",
            ingredients = "Cá hồi 150g, mì udon 220g, cải thìa, mè rang, sốt teriyaki.",
            allergyNote = "Chứa hải sản và đậu nành.",
            imageRes = R.drawable.dish_2,
            tagStyle = TagStyle.ORANGE
        ),
        DishDetailModel(
            id = "D11",
            name = "Cà ri rau củ đậu gà chay",
            tag = "Thuần chay",
            goalCategory = "Ăn chay",
            mealType = "Món chính",
            kcal = 470,
            protein = 21,
            carb = 62,
            fat = 14,
            price = 64000,
            rating = "4,8 (63)",
            description = "Đậu gà ninh mềm cùng khoai lang, bí đỏ và nước cốt dừa nhẹ ăn kèm cơm gạo lứt.",
            ingredients = "Đậu gà 130g, bí đỏ, khoai lang, gạo lứt, rau thơm.",
            allergyNote = "Thuần chay 100%, không đậu phộng.",
            imageRes = R.drawable.dish_4,
            tagStyle = TagStyle.GREEN
        ),
        DishDetailModel(
            id = "D12",
            name = "Sinh tố xanh bơ chuối protein",
            tag = "Detox & Năng lượng",
            goalCategory = "Cân bằng",
            mealType = "Đồ uống",
            kcal = 310,
            protein = 18,
            carb = 34,
            fat = 11,
            price = 45000,
            rating = "4,9 (91)",
            description = "Sinh tố cải bó xôi, chuối chín, bơ sáp và đạm thực vật ít đường giúp phục hồi nhanh.",
            ingredients = "Bơ sáp, chuối, cải bó xôi, hạt chia, sữa hạnh nhân.",
            allergyNote = "Chứa hạt hạnh nhân.",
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
            orderCode = "#NM10247",
            dateTime = "11/10/2026 • 10:05",
            deliverySlot = "11:30–11:45",
            status = "Chờ chế biến",
            itemsSummary = "1 × Cơm cá hồi rau xanh\n1 × Sinh tố xanh bơ chuối protein",
            totalAmount = 149000,
            address = "45 Pasteur, Bến Nghé, Quận 1",
            paymentMethod = "Chuyển khoản ngân hàng"
        ),
        CustomerOrder(
            orderCode = "#NM10245",
            dateTime = "11/10/2026 • 09:45",
            deliverySlot = "11:00–11:15",
            status = "Chờ giao hàng",
            itemsSummary = "1 × Bò xào rau củ\n1 × Salad tôm bơ",
            totalAmount = 173000,
            address = "12 Lê Duẩn, Bến Nghé, Quận 1",
            paymentMethod = "Tiền mặt khi nhận hàng"
        ),
        CustomerOrder(
            orderCode = "#NM10243",
            dateTime = "11/10/2026 • 09:20",
            deliverySlot = "10:45–11:00",
            status = "Đang giao",
            itemsSummary = "2 × Ức gà áp chảo sốt nấm",
            totalAmount = 145000,
            address = "88 Hai Bà Trưng, Bến Nghé, Quận 1",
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
    var userDailyKcalTarget = 2100
    var userAllergyNote = "Đậu phộng"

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

data class MealRegistration(
    val mealType: String,
    val quantity: Int,
    val dateString: String
)

sealed class MealValidationResult {
    object Valid : MealValidationResult()
    data class Invalid(val message: String) : MealValidationResult()
}

fun validateMealRegistration(reg: MealRegistration): MealValidationResult {
    val allowedTypes = listOf("Tiêu chuẩn", "Eat Clean", "Giảm cân", "Tăng cơ", "Gói ăn cân bằng", "Gói 1 ngày", "Gói 7 ngày", "Gói 14 ngày")
    if (reg.mealType.isBlank() || !allowedTypes.any { reg.mealType.contains(it, ignoreCase = true) }) {
        return MealValidationResult.Invalid("Loại suất ăn không hợp lệ!")
    }
    if (reg.quantity <= 0) {
        return MealValidationResult.Invalid("Số lượng suất ăn phải lớn hơn 0!")
    }
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        isLenient = false
    }
    val targetDate = try {
        dateFormat.parse(reg.dateString)
    } catch (e: Exception) {
        return MealValidationResult.Invalid("Định dạng ngày không hợp lệ (dd/MM/yyyy)!")
    }
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time

    if (targetDate != null && targetDate.before(today)) {
        return MealValidationResult.Invalid("Ngày đăng ký không được trong quá khứ!")
    }
    return MealValidationResult.Valid
}

