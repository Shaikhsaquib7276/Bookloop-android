package com.bookloop.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.bookloop.app.data.ApiClient
import com.bookloop.app.data.RazorpayOrderRequest
import com.bookloop.app.data.RazorpayVerifyRequest
import com.bookloop.app.ui.theme.BookLoopTheme
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject

class RazorpayTestActivity : ComponentActivity(), PaymentResultWithDataListener {
    private val status = mutableStateOf("Preparing test checkout…")
    private val canClose = mutableStateOf(false)
    private var expectedOrderId: String? = null
    private var verifying = false
    private val api by lazy { ApiClient.create(applicationContext) }
    private val ids by lazy { intent.getStringArrayListExtra("bookIds")?.distinct().orEmpty() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        expectedOrderId = savedInstanceState?.getString("orderId")
        setContent {
            BookLoopTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Razorpay sandbox checkout", style = MaterialTheme.typography.headlineSmall)
                        Text(status.value)
                        if (!canClose.value) CircularProgressIndicator()
                        if (canClose.value) Button(onClick = { finish() }) { Text("Return to BookLoop") }
                    }
                }
            }
        }
        if (!BuildConfig.ENABLE_RAZORPAY_TEST || ids.isEmpty() || ids.size > 20) {
            fail("Test payments are disabled or the cart is invalid.")
            return
        }
        if (savedInstanceState == null) startCheckout()
        else { status.value = "Waiting for the test payment result. Check My Orders before retrying."; canClose.value = true }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("orderId", expectedOrderId)
        super.onSaveInstanceState(outState)
    }

    private fun startCheckout() = lifecycleScope.launch {
        try {
            val order = api.createRazorpayOrder(RazorpayOrderRequest(ids))
            check(order.keyId.startsWith("rzp_test_")) { "Live payment keys are not allowed in this preview." }
            check(order.amount >= 100 && order.currency == "INR" && order.orderId.startsWith("order_")) { "Invalid server order." }
            expectedOrderId = order.orderId
            val checkout = Checkout()
            checkout.setKeyID(order.keyId)
            val options = JSONObject().apply {
                put("name", "BookLoop")
                put("description", "BookLoop test checkout")
                put("currency", order.currency)
                put("amount", order.amount)
                put("order_id", order.orderId)
            }
            status.value = "Complete or cancel the sandbox checkout."
            checkout.open(this@RazorpayTestActivity, options)
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { fail(e.message ?: "Unable to open test checkout.") }
    }

    override fun onPaymentSuccess(paymentId: String?, data: PaymentData?) {
        if (verifying) return
        val orderId = data?.orderId
        val signature = data?.signature
        if (orderId.isNullOrBlank() || signature.isNullOrBlank() || paymentId.isNullOrBlank() ||
            (expectedOrderId != null && expectedOrderId != orderId)) {
            fail("Payment response could not be validated. Check My Orders before retrying.")
            return
        }
        verifying = true
        canClose.value = false
        status.value = "Verifying payment with the BookLoop server…"
        lifecycleScope.launch {
            try {
                val result = api.verifyRazorpayPayment(RazorpayVerifyRequest(orderId, paymentId, signature))
                check(result.success) { result.error ?: "Server has not confirmed payment." }
                setResult(Activity.RESULT_OK, Intent().putStringArrayListExtra("bookIds", ArrayList(ids)))
                finish()
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { fail("Server verification failed or is unavailable. Check My Orders before attempting payment again.") }
            finally { verifying = false }
        }
    }

    override fun onPaymentError(code: Int, response: String?, data: PaymentData?) {
        fail("Test checkout was cancelled or failed (code " + code + "). Check My Orders before retrying.")
    }

    private fun fail(message: String) {
        status.value = message
        canClose.value = true
    }
}
