package com.urbansetu.app.wallet

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

data class Coupon(
    val id: String,
    val code: String,
    val title: String,
    val terms: String
)

class WalletViewModel : ViewModel() {
    private val _points = MutableStateFlow(1250)
    val points: StateFlow<Int> = _points

    fun canRedeem(cost: Int) = _points.value >= cost

    fun addPoints(amount: Int) {
        _points.value = _points.value + amount
    }

    fun redeem(
        brandId: String,
        title: String,
        terms: String,
        cost: Int
    ): Coupon? {
        return if (canRedeem(cost)) {
            _points.value = _points.value - cost
            Coupon(
                id = UUID.randomUUID().toString(),
                code = "URBAN-${brandId.uppercase()}-${(1000..9999).random()}",
                title = title,
                terms = terms
            )
        } else null
    }
}
