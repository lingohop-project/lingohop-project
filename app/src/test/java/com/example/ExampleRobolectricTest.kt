package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CourseRegistry
import com.example.data.FillInBlankExercise
import com.example.data.ListeningExercise
import com.example.data.MultipleChoiceExercise
import com.example.data.WordBankExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches LingoHop`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LingoHop", appName)
    }

    @Test
    fun `english course has all 74 units and all exercise types`() {
        val course = CourseRegistry.getCourse("en")
        assertEquals(74, course.units.size)

        val allExercises = course.units.flatMap { it.lessons }.flatMap { it.exercises }
        assertTrue(allExercises.any { it is MultipleChoiceExercise })
        assertTrue(allExercises.any { it is WordBankExercise })
        assertTrue(allExercises.any { it is FillInBlankExercise })
        assertTrue(allExercises.any { it is ListeningExercise })
    }
}
