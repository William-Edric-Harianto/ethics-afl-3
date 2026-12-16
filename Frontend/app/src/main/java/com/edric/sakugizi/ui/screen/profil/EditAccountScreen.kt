package com.edric.sakugizi.ui.screen.profil

import com.edric.sakugizi.ui.widget.general.*
import com.edric.sakugizi.ui.widget.profile.SakuBirthdayField
import com.edric.sakugizi.ui.widget.profile.SakuSexSelector

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.viewmodels.ProfileViewModel

/**
 * S27 — Profil: Ubah Profil (Account, Nickname, Birthday & Sex Editor).
 */
@Composable
fun EditAccountScreen(
    profileViewModel: ProfileViewModel,
    displayName: String?,
    token: String,
    sessionVersion: Int,
    onBack: () -> Unit,
    onUpdateDisplayName: (String) -> Unit
) {
    val state by profileViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by profileViewModel.requestState.collectAsStateWithLifecycle()
    val user = state.user

    LaunchedEffect(token, sessionVersion) {
        profileViewModel.clearError()
        profileViewModel.clearNotice()
        profileViewModel.load(token, sessionVersion)
    }

    var nickname by remember(displayName, user?.username) {
        mutableStateOf(displayName?.takeIf { it.isNotBlank() } ?: user?.username ?: "")
    }
    var username by remember(user?.username) { mutableStateOf(user?.username ?: "") }
    var birthday by remember(user?.birthday) { mutableStateOf(user?.birthday ?: "") }
    var sex by remember(user?.sex) {
        mutableStateOf(user?.sex?.let { SakuNutritionUtils.sexApiToLabel(it) } ?: "")
    }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val usernameRegex = remember { Regex("^[a-zA-Z0-9_]{3,50}$") }
    val birthdayValid = birthday.isBlank() || SakuDateUtils.isValidBirthday(birthday)
    val isValid = nickname.trim().isNotEmpty() &&
        usernameRegex.matches(username.trim()) &&
        birthdayValid &&
        (password.isEmpty() || password.length >= 6) &&
        !requestState.loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuSubHeader(title = "Ubah Profil", onBack = onBack)

        Spacer(Modifier.height(10.dp))
        RequestStatus(model = profileViewModel)

        state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
            Spacer(Modifier.height(10.dp))
            SakuNoticeBanner(message = msg)
        }

        Spacer(Modifier.height(16.dp))
        SakuPageTitle(
            title = "Biar makin akrab",
            description = "Nama panggilan, tanggal lahir, dan profilmu membantu Saku menghitung gizi dengan tepat."
        )

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Nama Panggilan",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "cth: Nadia"
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Username",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = "cth: rani_sehat"
            )

            Spacer(Modifier.height(18.dp))
            SakuBirthdayField(
                value = birthday,
                onValueChange = { birthday = it }
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Jenis Kelamin",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuSexSelector(
                selected = sex,
                onSelect = { sex = it },
                compact = true
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Kata Sandi Baru (opsional)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Minimal 6 karakter, boleh dikosongkan",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
            )

            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .clickable { showPassword = !showPassword }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = if (showPassword) "Sembunyikan sandi" else "Lihat sandi",
                    fontFamily = SakuBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = SakuActivePillText
                )
            }

            Spacer(Modifier.height(14.dp))
            SakuPrimaryButton(
                text = "Simpan Perubahan",
                enabled = isValid,
                onClick = {
                    val trimmedName = nickname.trim()
                    val trimmedUser = username.trim()
                    val nextPass = password
                    profileViewModel.saveAccount(
                        token = token,
                        newUsername = trimmedUser,
                        newPassword = nextPass,
                        newBirthday = birthday.trim().ifEmpty { null },
                        newSexLabel = sex.ifBlank { null }
                    ) {
                        onUpdateDisplayName(trimmedName)
                        password = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
