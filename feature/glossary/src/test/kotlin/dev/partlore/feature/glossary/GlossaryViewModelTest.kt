package dev.partlore.feature.glossary

import dev.partlore.core.model.ContentProblem
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.FakeContentRepository
import dev.partlore.core.testing.MainDispatcherRule
import dev.partlore.core.testing.SampleContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GlossaryViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test
    fun loadsTheTerms() =
        assertEquals(ContentResult.Ok(SampleContent.glossary), GlossaryViewModel(FakeContentRepository()).state.value)

    @Test
    fun aFailedPackShowsTheProblem() {
        val failed = ContentResult.Failed(ContentProblem.Damaged, "sample")
        assertEquals(failed, GlossaryViewModel(FakeContentRepository(glossary = failed)).state.value)
    }
}
