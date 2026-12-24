package com.abhinay.ISLEnglishGujaratiApp

import com.abhinay.ISLEnglishGujaratiApp.data.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class QuizMeaningTest {
    @Test fun everyQuestionHasAClipAndNoTwoAnswersMeanTheSame() {
        repeat(20) { seed ->
            Quiz.build(SignCatalog.all, SignCatalog.all.size, Random(seed)).forEach { q ->
                assertNotNull(q.sign.id, SignMedia.of(q.sign.id))
                q.options.forEachIndexed { i, a -> q.options.drop(i + 1).forEach { b -> assertFalse("${a.id} and ${b.id}", a.meansTheSameAs(b)) } }
            }
        }
    }

    @Test fun houseAndHomeMeanTheSame() {
        val words = SignCatalog.words.associateBy { it.id }
        assertTrue(words.getValue("house").meansTheSameAs(words.getValue("home")))
        assertFalse(words.getValue("house").meansTheSameAs(words.getValue("school")))
    }
}
