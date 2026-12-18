package com.example.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestoreException

object FirestoreErrorHandler {
    private const val TAG = "RafeeqiFirestore"

    fun handleFirestoreError(
        operation: String,
        error: Throwable,
        language: AppLanguage = AppLanguage.ARABIC
    ): String {
        val en = language == AppLanguage.ENGLISH
        if (error is FirebaseFirestoreException) {
            when (error.code) {
                FirebaseFirestoreException.Code.FAILED_PRECONDITION -> {
                    Log.e(TAG, "[$operation] Missing composite index: ${error.message}")
                    return if (en) {
                        "A database index is required for this operation."
                    } else {
                        "يلزم فهرس قاعدة البيانات لهذه العملية، تم تسجيل التفاصيل."
                    }
                }
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
                    Log.e(TAG, "[$operation] Permission denied: ${error.message}")
                    return if (en) {
                        "Unable to access cloud data — please check your sign-in status."
                    } else {
                        "تعذر الوصول للبيانات السحابية — يرجى التحقق من تسجيل الدخول."
                    }
                }
                FirebaseFirestoreException.Code.UNAVAILABLE -> {
                    Log.w(TAG, "[$operation] Network unavailable: ${error.message}")
                    return if (en) {
                        "Cloud connection unavailable. Changes will sync when back online."
                    } else {
                        "لا يوجد اتصال بالسحابة حالياً، سيُعاد المزامنة تلقائياً عند توفر الشبكة."
                    }
                }
                else -> {
                    Log.e(TAG, "[$operation] Firestore error ${error.code}: ${error.message}")
                }
            }
        } else {
            Log.e(TAG, "[$operation] Unexpected error: ${error.message}", error)
        }
        return error.localizedMessage ?: if (en) {
            "Unexpected error during cloud sync"
        } else {
            "حدث خطأ غير متوقع أثناء المزامنة"
        }
    }
}
