package com.example.suneungai.data

import androidx.compose.ui.graphics.Color
import com.example.suneungai.ui.theme.*

data class Subject(
    val id: String,
    val name: String,
    val description: String,
    val color: Color,
    val emoji: String
)

val subjects = listOf(
    Subject(
        id = "korean",
        name = "국어",
        description = "문학·문법·독서",
        color = RedSubject,
        emoji = "📚"
    ),
    Subject(
        id = "math",
        name = "수학",
        description = "미적분·확률·기하",
        color = BlueSubject,
        emoji = "🧮"
    ),
    Subject(
        id = "english",
        name = "영어",
        description = "독해·문법·어휘",
        color = TealSubject,
        emoji = "🌍"
    ),
    Subject(
        id = "biology",
        name = "생명과학",
        description = "세포·유전·생태",
        color = GreenSubject,
        emoji = "🧬"
    ),
    Subject(
        id = "earth_science",
        name = "지구과학",
        description = "지질·천문·대기",
        color = OrangeSubject,
        emoji = "🌏"
    )
)

data class Message(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
