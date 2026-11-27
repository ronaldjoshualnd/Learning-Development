package com.example

import com.example.data.content.AssessmentBankCook
import com.example.data.content.AssessmentBankHelper
import com.example.data.content.AssessmentBankLeader
import com.example.data.content.CurriculumRepository
import com.example.data.content.SimulationBank
import com.example.data.model.CareerLevel
import com.example.data.model.TestType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `assessment banks provide 15 distinct pre and post test questions per level`() {
        val banks = listOf(
            CareerLevel.COOK_HELPER to (AssessmentBankHelper.preTest to AssessmentBankHelper.postTest),
            CareerLevel.COOK to (AssessmentBankCook.preTest to AssessmentBankCook.postTest),
            CareerLevel.LEADER_COOK to (AssessmentBankLeader.preTest to AssessmentBankLeader.postTest)
        )

        banks.forEach { (level, pair) ->
            val (pre, post) = pair
            assertEquals("Pre-Test size for ${level.title}", 15, pre.size)
            assertEquals("Post-Test size for ${level.title}", 15, post.size)
            assertTrue(pre.all { it.level == level && it.testType == TestType.PRE_TEST })
            assertTrue(post.all { it.level == level && it.testType == TestType.POST_TEST })
            assertTrue(pre.all { it.correctIndex in it.options.indices && it.options.size >= 2 })
            assertTrue(post.all { it.correctIndex in it.options.indices && it.options.size >= 2 })
            val prePrompts = pre.map { it.prompt }.toSet()
            val postPrompts = post.map { it.prompt }.toSet()
            assertTrue("Pre and Post prompts must be distinct for ${level.title}", prePrompts.intersect(postPrompts).isEmpty())
        }
    }

    @Test
    fun `curriculum and simulation repositories meet minimum interactive coverage`() {
        assertEquals(17, CurriculumRepository.kitchenObjects.size)
        assertEquals(7, CurriculumRepository.haccpPrinciples.size)
        assertEquals(6, CurriculumRepository.haccpFlowStages.size)
        assertEquals(3, CurriculumRepository.bnspCompetencyMaps.size)
        assertEquals(4, CurriculumRepository.bpomGuidelines.size)

        CareerLevel.entries.forEach { lvl ->
            val sims = SimulationBank.scenarios.filter { it.level == lvl }
            assertTrue("At least 3 branching simulations for ${lvl.title}", sims.size >= 3)
            assertTrue(sims.all { s -> s.options.any { it.isBestChoice } })
        }
    }
}
