package com.dealshot.app.presentation.mobile.subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dealshot.app.R
import com.dealshot.app.data.subscription.SubscriptionPlan
import com.dealshot.app.presentation.shared.subscription.SubscriptionIntent
import com.dealshot.app.presentation.shared.subscription.SubscriptionState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ---------- Theme colors ----------
private val BgDark = Color(0xFF000000)
private val CardBg = Color(0xFF16111F)
private val CardBgDark = Color(0xFF110D18)
private val Gold = Color(0xFFF5C85A)
private val GoldDark = Color(0xFFD4A030)
private val TextMuted = Color(0xFF94A3B8)
private val TextSecondary = Color(0xFFC4C0CE)
private val BorderMuted = Color(0xFF2A2433)

private data class PriceBreakdown(
    val basePrice: Double,
    val gstAmount: Double,
    val totalPrice: Double
)

private fun calculatePriceBreakdown(totalPriceInt: Int): PriceBreakdown {
    val total = totalPriceInt.toDouble()
    val base = total / 1.18
    val gst = total - base
    return PriceBreakdown(
        basePrice = base,
        gstAmount = gst,
        totalPrice = total
    )
}

private fun formatPriceInt(price: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
    return "₹" + formatter.format(price)
}

private fun formatPriceDouble(price: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
    formatter.maximumFractionDigits = 2
    formatter.minimumFractionDigits = 2
    return "₹" + formatter.format(price)
}

private fun formatActivationDates(durationDays: Int): Pair<String, String> {
    val calendar = Calendar.getInstance()
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.Builder().setLanguage("en").setRegion("IN").build())
    val startStr = sdf.format(calendar.time)
    calendar.add(Calendar.DAY_OF_YEAR, durationDays)
    val endStr = sdf.format(calendar.time)
    return Pair(startStr, endStr)
}

@Composable
fun MobileCheckoutScreen(
    state: SubscriptionState,
    onIntent: (SubscriptionIntent) -> Unit,
    onBack: () -> Unit
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Gold)
        }
        return
    }

    val selectedPlan = state.selectedPlan ?: state.plans.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. TOP HEADER (Back Button + Centered Checkout Title)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D1826))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Gold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Checkout",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(40.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Error Banner if API call fails
            if (state.error != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF381F19))
                        .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = state.error,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onIntent(SubscriptionIntent.RetryLoadClicked) }) {
                        Text(text = "Retry", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. ORDER SUMMARY SECTION
            Text(
                text = "ORDER SUMMARY",
                color = Gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Complete Your Subscription",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. SWITCH PLAN SECTION
            if (state.plans.isNotEmpty()) {
                Text(
                    text = "SWITCH PLAN",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(state.plans) { plan ->
                        val isSelected = selectedPlan?.id == plan.id
                        PlanPillCard(
                            plan = plan,
                            isSelected = isSelected,
                            onClick = {
                                onIntent(SubscriptionIntent.PlanSelected(plan))
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // 4. SELECTED PLAN DETAILS CARD
            if (selectedPlan != null) {
                SelectedPlanDetailsCard(plan = selectedPlan)
                Spacer(modifier = Modifier.height(20.dp))

                // 5. PRICE DETAILS CARD
                val breakdown = calculatePriceBreakdown(selectedPlan.price)
                PriceDetailsCard(
                    breakdown = breakdown,
                    currency = selectedPlan.currency
                )
                Spacer(modifier = Modifier.height(20.dp))

                // 6. IMMEDIATE ACTIVATION CARD
                val (startDate, endDate) = formatActivationDates(selectedPlan.durationDays)
                ActivationInfoCard(
                    startDate = startDate,
                    endDate = endDate,
                    durationDays = selectedPlan.durationDays
                )
                Spacer(modifier = Modifier.height(28.dp))

                // 7. PAY BUTTON
                Button(
                    onClick = { onIntent(SubscriptionIntent.SubscribeClicked) },
                    enabled = !state.isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(listOf(GoldDark, Gold))
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Gray.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (state.isProcessing) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Processing...",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Pay",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pay ${formatPriceInt(selectedPlan.price)} & Subscribe",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

// ---------- 3. Switch Plan Pill Item ----------
@Composable
private fun PlanPillCard(
    plan: SubscriptionPlan,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(pillShape)
            .background(if (isSelected) Gold else CardBg)
            .border(
                1.dp,
                if (isSelected) Gold else BorderMuted,
                pillShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color.Black else Color.Transparent)
                .border(
                    1.5.dp,
                    if (isSelected) Color.Black else Gold,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = plan.name,
            color = if (isSelected) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = formatPriceInt(plan.price),
            color = if (isSelected) Color.Black.copy(alpha = 0.8f) else TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ---------- 4. Selected Plan Details Card ----------
@Composable
private fun SelectedPlanDetailsCard(
    plan: SubscriptionPlan
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(CardBg)
            .border(1.5.dp, Gold, cardShape)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val durationText = if (plan.durationDays >= 365) {
                    "Annual Membership (${plan.durationDays} days)"
                } else {
                    "Monthly Membership (${plan.durationDays} days)"
                }
                Text(
                    text = durationText,
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }

            Text(
                text = formatPriceInt(plan.price),
                color = Gold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = BorderMuted, thickness = 1.dp)
        Spacer(modifier = Modifier.height(14.dp))

        // Feature Badges Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val qualityLabel = if (plan.hdr4kAvailable) "4K" else if (plan.hdAvailable) "HD" else "SD"
            FeaturePillBadge(
                icon = {
                    Box(
                        modifier = Modifier
                            .border(1.dp, Gold, RoundedCornerShape(3.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = qualityLabel,
                            color = Gold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = qualityLabel
            )

            val deviceLabel = if (plan.watchOnLaptopAndTV) "Laptop & TV" else "1 Devices"
            FeaturePillBadge(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.iphone),
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(14.dp)
                    )
                },
                text = deviceLabel
            )

            FeaturePillBadge(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.play_fill),
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(12.dp)
                    )
                },
                text = "${plan.simultaneousStreams} Streams"
            )
        }
    }
}

@Composable
private fun FeaturePillBadge(
    icon: @Composable () -> Unit,
    text: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF221B2E))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ---------- 5. Price Details Card ----------
@Composable
private fun PriceDetailsCard(
    breakdown: PriceBreakdown,
    currency: String
) {
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(CardBg)
            .border(1.dp, BorderMuted, cardShape)
            .padding(20.dp)
    ) {
        Text(
            text = "PRICE DETAILS",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Base Subscription Price", color = TextSecondary, fontSize = 14.sp)
            Text(text = formatPriceDouble(breakdown.basePrice), color = Color.White, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "GST (18% inclusive)", color = TextSecondary, fontSize = 14.sp)
            Text(text = formatPriceDouble(breakdown.gstAmount), color = Color.White, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = BorderMuted, thickness = 1.dp)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total Payable Amount",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatPriceInt(breakdown.totalPrice.toInt()),
                color = Gold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ---------- 6. Activation Info Card ----------
@Composable
private fun ActivationInfoCard(
    startDate: String,
    endDate: String,
    durationDays: Int
) {
    val cardShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(CardBgDark)
            .border(1.dp, BorderMuted, cardShape)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2A2033)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.sparkles),
                contentDescription = "Activation",
                tint = Gold,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Immediate Activation",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Valid from $startDate until $endDate ($durationDays days).",
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}
