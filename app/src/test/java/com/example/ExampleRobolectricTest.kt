package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BlueNova", appName)
  }

  @Test
  fun `mainViewModel initializes without null pointer exception`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = com.example.calculator.ui.viewmodel.MainViewModel(app)
    org.junit.Assert.assertNotNull(viewModel.conversionState.value)
    org.junit.Assert.assertNotNull(viewModel.formulaResult.value)
  }
}
