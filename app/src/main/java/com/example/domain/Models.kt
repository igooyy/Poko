package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CatBills
import com.example.ui.theme.CatCoffee
import com.example.ui.theme.CatFood
import com.example.ui.theme.CatFun
import com.example.ui.theme.CatSaving
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatTopUp
import com.example.ui.theme.CatTransfer
import com.example.ui.theme.CatTransport

enum class TransactionType {
    INCOME,
    EXPENSE,
}

enum class TxCategory(
    val labelId: String,
    val labelEn: String,
    val color: Color,
    val icon: ImageVector,
) {
    FOOD("Makan", "Food", CatFood, Icons.Rounded.Fastfood),
    COFFEE("Kopi & Snack", "Coffee", CatCoffee, Icons.Rounded.Coffee),
    TRANSPORT("Transport", "Transport", CatTransport, Icons.Rounded.DirectionsCar),
    SHOPPING("Belanja", "Shopping", CatShopping, Icons.Rounded.ShoppingBag),
    BILLS("Tagihan", "Bills", CatBills, Icons.Rounded.ReceiptLong),
    FUN("Hiburan", "Fun", CatFun, Icons.Rounded.Movie),
    TRANSFER("Transfer", "Transfer", CatTransfer, Icons.Rounded.SwapHoriz),
    TOP_UP("Top Up", "Top Up", CatTopUp, Icons.Rounded.AccountBalanceWallet),
    SAVING("Kantong", "Pockets", CatSaving, Icons.Rounded.Savings);

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelId
}

enum class MascotMood {
    HAPPY,
    PROUD,
    SHOCKED,
    SLEEPY,
    THINKING,
    EXCITED,
    WINK,
}

enum class ThemeMode(val labelId: String, val labelEn: String) {
    SYSTEM("Ikuti Sistem", "Follow System"),
    LIGHT("Terang", "Light"),
    DARK("Gelap", "Dark");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelId
}

enum class AppLanguage(val label: String) {
    ID("Bahasa Indonesia"),
    EN("English (UI)"),
}

enum class PocketTheme(
    val label: String,
    val color: Color,
    val icon: ImageVector,
) {
    TRAVEL("Liburan", Color(0xFF7048FF), Icons.Rounded.FlightTakeoff),
    GADGET("Gadget", Color(0xFF28B5E1), Icons.Rounded.PhoneIphone),
    EMERGENCY("Dana Darurat", Color(0xFF14B88A), Icons.Rounded.Shield),
    FUN("Konser & Hobi", Color(0xFFFF5C93), Icons.Rounded.Star),
}

data class PokoAdvice(
    val title: String,
    val body: String,
    val tag: String,
    val mood: MascotMood,
)

data class CategoryBreakdown(
    val category: TxCategory,
    val amount: Long,
    val percent: Float,
)

data class BarChartPoint(
    val label: String,
    val amount: Long,
)

data class InsightSummary(
    val totalIncome: Long,
    val totalExpense: Long,
    val prevMonthExpense: Long,
    val deltaPercent: Int,
    val topCategory: TxCategory?,
    val headlineComment: String,
    val mood: MascotMood,
    val categoryBreakdown: List<CategoryBreakdown>,
    val weeklyBars: List<BarChartPoint>,
    val monthlyBars: List<BarChartPoint>,
    val advices: List<PokoAdvice>,
)

data class QrisMerchant(
    val id: String,
    val name: String,
    val area: String,
    val category: TxCategory,
    val suggestedAmount: Long,
    val nmid: String,
)

data class SplitItemRow(
    val id: Int,
    val name: String,
    val price: Long,
    val assignedContactId: Int?,
)
