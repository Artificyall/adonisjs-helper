package com.artificyal.adonisjs

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectNamesTest {

    @Test
    fun acceptsUsualProjectNames() {
        listOf("my-adonis-app", "api_v2", "Blog", "shop.backend", "a").forEach {
            assertTrue(it, ProjectNames.isValid(it))
        }
    }

    @Test
    fun rejectsAnythingAShellCouldInterpret() {
        listOf(
            "", " ", "my app", "app\"; rm -rf ~; echo \"", "\$(whoami)", "`id`", "a;b", "a&&b", "a|b",
            "a>b", "a'b", "-rf", ".hidden", "..", "../escape", "a/b", "a\\b", "a\nb", "\$HOME", "a%PATH%", "x".repeat(215)
        ).forEach {
            assertFalse(it, ProjectNames.isValid(it))
        }
    }
}
