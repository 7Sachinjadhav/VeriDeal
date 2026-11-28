package com.verideal.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verideal.app.data.model.HashVerificationStatus
import com.verideal.app.data.model.ProposalStatus
import com.verideal.app.data.model.VerificationStatus
import com.verideal.app.ui.theme.*

@Composable
fun VeriDealBadge(
    text: String,
    textColor: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun VerificationStatusBadge(status: VerificationStatus, modifier: Modifier = Modifier) {
    when (status) {
        VerificationStatus.VERIFIED -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusSuccessBg)
                    .border(1.dp, StatusSuccessBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = StatusSuccess,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "VERIFIED",
                    color = StatusSuccess,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        VerificationStatus.EVIDENCE_BACKED -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusTealBg)
                    .border(1.dp, StatusTealBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = SecondaryTeal,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "EVIDENCE ATTACHED",
                    color = SecondaryTeal,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        VerificationStatus.SELF_DECLARED -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SurfaceVariantLight)
                    .border(1.dp, CardBorderLight, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SELF DECLARED",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ProposalStatusBadge(status: ProposalStatus, modifier: Modifier = Modifier) {
    val (text, textColor, bgColor, borderColor) = when (status) {
        ProposalStatus.DRAFT -> Quad("DRAFT", TextSecondary, SurfaceVariantLight, CardBorderLight)
        ProposalStatus.SUBMITTED -> Quad("SUBMITTED", StatusInfo, StatusInfoBg, StatusInfoBorder)
        ProposalStatus.IN_REVIEW -> Quad("UNDER REVIEW", PrimaryBlue, StatusInfoBg, StatusInfoBorder)
        ProposalStatus.REVISION_REQUESTED -> Quad("REVISION REQUESTED", StatusWarning, StatusWarningBg, StatusWarningBorder)
        ProposalStatus.APPROVED -> Quad("APPROVED", StatusSuccess, StatusSuccessBg, StatusSuccessBorder)
        ProposalStatus.CONTRACT_SIGNED -> Quad("CONTRACT SIGNED", SecondaryTeal, StatusTealBg, StatusTealBorder)
    }
    VeriDealBadge(text, textColor, bgColor, borderColor, modifier)
}

@Composable
fun ContractHashBadge(status: HashVerificationStatus, modifier: Modifier = Modifier) {
    when (status) {
        HashVerificationStatus.VERIFIED_INTEGRITY -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusSuccessBg)
                    .border(1.dp, StatusSuccessBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = StatusSuccess,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SHA-256 VERIFIED",
                    color = StatusSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        HashVerificationStatus.CONTENT_MISMATCH_DETECTED -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusErrorBg)
                    .border(1.dp, StatusErrorBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = StatusError,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "TAMPER DETECTED",
                    color = StatusError,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        HashVerificationStatus.PENDING_VERIFICATION -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusWarningBg)
                    .border(1.dp, StatusWarningBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = StatusWarning,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "PENDING CHECK",
                    color = StatusWarning,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
