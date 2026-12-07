package com.dealshot.app.presentation.mobile.subscription

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dealshot.app.presentation.shared.subscription.SubscriptionEffect
import com.dealshot.app.presentation.shared.subscription.SubscriptionIntent
import com.dealshot.app.presentation.shared.subscription.SubscriptionViewModel

@Composable
fun MobileCheckoutRoute(
    planId: String? = null,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit,
    viewModel: SubscriptionViewModel = viewModel()
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value

    LaunchedEffect(planId, state.plans) {
        if (!planId.isNullOrBlank() && state.plans.isNotEmpty()) {
            val target = state.plans.firstOrNull { it.id == planId }
            if (target != null) {
                viewModel.onIntent(SubscriptionIntent.PlanSelected(target))
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SubscriptionEffect.NavigateBack -> {
                    onBack()
                }
                SubscriptionEffect.ShowSuccessDialog -> {
                    onPaymentSuccess()
                }
                else -> {}
            }
        }
    }

    MobileCheckoutScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack
    )
}
