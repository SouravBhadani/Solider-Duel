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
    assertEquals("12 Soldiers", appName)
  }

  @Test
  fun `index html asset is bundled`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val content = context.assets.open("index.html").bufferedReader().use { it.readText() }
    org.junit.Assert.assertTrue(content.contains("12 Soldiers Duel"))
  }
}
