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
    assertEquals("ONLYCFC", appName)
  }

  @Test
  fun `verify tagline and independent disclaimer resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Everything Chelsea. All in one place.", context.getString(R.string.brand_tagline))
    val disclaimer = context.getString(R.string.independent_disclaimer)
    org.junit.Assert.assertTrue(disclaimer.contains("independent", ignoreCase = true))
  }
}
