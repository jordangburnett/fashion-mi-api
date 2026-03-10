package com.oriongrey.fashionmiapi.graphql

import com.netflix.graphql.dgs.DgsQueryExecutor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class OutfitSuggestionsDataFetcherTests(
    @Autowired private val dgsQueryExecutor: DgsQueryExecutor,
) {

    @Test
    fun `returns all outfit suggestions when no filter is provided`() {
        val titles = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
            """
            {
              outfitSuggestions {
                title
              }
            }
            """.trimIndent(),
            "data.outfitSuggestions[*].title",
            MutableList::class.java,
        ) as List<*>

        assertThat(titles).containsExactly("City Tailoring", "Weekend Layers", "Evening Statement")
    }

    @Test
    fun `filters outfit suggestions by occasion`() {
        val titles = dgsQueryExecutor.executeAndExtractJsonPathAsObject(
            """
            {
              outfitSuggestions(occasion: "evening") {
                title
              }
            }
            """.trimIndent(),
            "data.outfitSuggestions[*].title",
            MutableList::class.java,
        ) as List<*>

        assertThat(titles).containsExactly("Evening Statement")
    }
}
