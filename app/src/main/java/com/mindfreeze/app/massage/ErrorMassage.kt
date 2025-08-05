package com.mindfreeze.app.massage

object ErrorMassage {

    const val email = "Phone/Email can't be empty."
    const val netWork = "Check your internet connection."
    const val serverError = "Failed to retrieve data due to a server error."
    const val profileError = "Please complete your profile."
    const val session = "Your session has expired. Please log in again to continue."
    const val emailValidation = "Enter Valid Email or Mobile Number"
    const val password = "Password can't be empty."
    const val phoneNumber = "Phone Number can't be empty."
    const val quizId = "Quiz Id can't be empty."
    const val permissionError = "This app needs permission to use this feature. You can grant them in app settings."
    const val name = "Name can't be empty."
    const val emailError = "Email can't be empty."
    const val passwordError = "Password can't be empty."
    const val phoneValidationError = "Enter valid phone number."
    const val otpShow = "OTP has been sent to your mobile number/email."
    const val profileSms = "profile updated successfully"
    const val emailValidationError = "Enter valid email"
    const val query = "Query can't be empty."
    const val otpError = "incorrect OTP"
    const val otp = "OTP can't be empty"
    const val passNew = "New password can't be empty"
    const val passReNew = "Re-enter new password can't be empty"
    const val passNotMatch = "Password in both field don't match"


    // store key
    const val PREFERENCES = "mindfreezePrefs"
    const val Token = "Token"
    const val PROFILESTATUS = "Profile_Status"
    const val LOGINTYPE = "Login_type"
    const val hasLogined = "hasLogined"

    // Api Url
    const val URL="https://mindfreeze.tgastaging.com/api/"

    // Api End Point
    const val LOGIN = "login"
    const val upDateProfile = "update_profile"
    const val SignUpOtp = "Sign_Up_Otp"
    const val forgotSendOtp = "send_otp"
    const val verifyOtp = "verify_otp"
    const val support = "contact_support"
    const val myGameSHow = "game_show_list"
    const val logOut = "logout"
    const val getProfile = "get_profile"
    const val SignupVerifyOtp = "signup_verify_otp"
}