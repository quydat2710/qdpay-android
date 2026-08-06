package com.qdpay.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.qdpay.app.auth.ui.KycPromptScreen
import com.qdpay.app.auth.ui.LoginScreen
import com.qdpay.app.auth.ui.OtpVerifyScreen
import com.qdpay.app.auth.ui.PhoneEntryScreen
import com.qdpay.app.auth.ui.SetProfileScreen
import com.qdpay.app.auth.ui.SetupPassPinScreen
import com.qdpay.app.kyc.ui.KycCaptureScreen
import com.qdpay.app.kyc.ui.KycStatusScreen
import com.qdpay.app.qr.ui.QrScanScreen
import com.qdpay.app.wallet.ui.DepositScreen
import com.qdpay.app.wallet.ui.TransferScreen
import com.qdpay.app.wallet.ui.WithdrawScreen

@Composable
fun QdpayNavGraph(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsState()
    val currentEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(isLoggedIn) {
        val currentRoute = currentEntry?.destination?.route
        val onAuthScreen = currentRoute == LoginRoute::class.qualifiedName ||
            currentRoute == PhoneEntryRoute::class.qualifiedName
        if (!isLoggedIn && !onAuthScreen) {
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) HomeRoute else LoginRoute,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        // Step 1: Đăng ký thông tin tài khoản mới
        composable<PhoneEntryRoute> {
            PhoneEntryScreen(
                onOtpRequested = { phone -> navController.navigate(OtpVerifyRoute(phone)) },
                onNavigateToLogin = { navController.navigate(LoginRoute) }
            )
        }

        // Step 2: Xác thực mã OTP (6 ô số + đếm ngược 179s)
        composable<OtpVerifyRoute> {
            OtpVerifyScreen(
                onVerified = { preAuthToken -> navController.navigate(SetProfileRoute(preAuthToken)) }
            )
        }

        // Step 3: Hoàn tất hồ sơ (Họ tên/Email/Ngày sinh/Mã giới thiệu) + tạo mật khẩu đăng nhập
        composable<SetProfileRoute> {
            SetProfileScreen(
                onContinue = { preAuthToken, password, fullName, email, referralCode, dateOfBirth ->
                    navController.navigate(
                        SetupPassPinRoute(preAuthToken, password, fullName, email, referralCode, dateOfBirth)
                    )
                }
            )
        }

        // Step 4: Đặt mã PIN cho Soft OTP + Dialog thành công
        composable<SetupPassPinRoute> {
            SetupPassPinScreen(
                onDone = {
                    navController.navigate(KycPromptRoute) {
                        popUpTo(PhoneEntryRoute) { inclusive = true }
                    }
                }
            )
        }

        // Step 5: Màn hình Định danh / Liên kết ngân hàng
        composable<KycPromptRoute> {
            KycPromptScreen(
                onSkip = {
                    navController.navigate(HomeRoute) { popUpTo(0) { inclusive = true } }
                },
                onProceed = {
                    navController.navigate(KycCaptureRoute)
                }
            )
        }

        // Màn hình Đăng Nhập
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = { navController.navigate(HomeRoute) { popUpTo(0) { inclusive = true } } },
                onNavigateToRegister = { navController.navigate(PhoneEntryRoute) }
            )
        }

        // Trang Chủ Ví QDPAY
        composable<HomeRoute> {
            MainScreen(
                onNavigateToKyc = { navController.navigate(KycCaptureRoute) },
                onNavigateToTransfer = { phone -> navController.navigate(TransferRoute(phone ?: "")) },
                onNavigateToDeposit = { navController.navigate(DepositRoute) },
                onNavigateToWithdraw = { navController.navigate(WithdrawRoute) },
                onNavigateToQrScan = { navController.navigate(QrScanRoute) }
            )
        }

        // Quét Căn Cước Công Dân eKYC
        composable<KycCaptureRoute> {
            KycCaptureScreen(
                onCompleted = { navController.navigate(KycStatusRoute) { popUpTo<HomeRoute>() } }
            )
        }

        composable<KycStatusRoute> {
            KycStatusScreen()
        }

        composable<TransferRoute> {
            TransferScreen(onDone = { navController.popBackStack() })
        }

        composable<DepositRoute> {
            DepositScreen(onDone = { navController.popBackStack() })
        }

        composable<WithdrawRoute> {
            WithdrawScreen(onDone = { navController.popBackStack() })
        }

        // Quét Mã QR & Mã QR Cá Nhân Nhận Tiền
        composable<QrScanRoute> {
            QrScanScreen(
                onNavigateBack = { navController.popBackStack() },
                onQrScanned = { accountNumber, amount ->
                    navController.navigate(TransferRoute(prefillAccountNumber = accountNumber, prefillAmount = amount ?: "")) {
                        popUpTo<QrScanRoute> { inclusive = true }
                    }
                }
            )
        }
    }
}
