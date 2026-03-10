package com.oriongrey.fashionmiapi.graphql

import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument

@DgsComponent
class OutfitSuggestionsDataFetcher {

    private val suggestions = listOf(
        OutfitSuggestion(
            id = "city-tailoring",
            title = "City Tailoring",
            occasion = "work",
            palette = listOf("charcoal", "ivory", "camel"),
            layers = listOf("relaxed blazer", "silk shell", "wide-leg trousers"),
        ),
        OutfitSuggestion(
            id = "weekend-layers",
            title = "Weekend Layers",
            occasion = "casual",
            palette = listOf("ecru", "sage", "washed indigo"),
            layers = listOf("boxy overshirt", "ribbed tank", "straight denim"),
        ),
        OutfitSuggestion(
            id = "evening-statement",
            title = "Evening Statement",
            occasion = "evening",
            palette = listOf("black", "oxblood", "silver"),
            layers = listOf("draped top", "bias-cut skirt", "structured coat"),
        ),
    )

    @DgsQuery
    fun outfitSuggestions(@InputArgument occasion: String?): List<OutfitSuggestion> =
        suggestions.filter { suggestion ->
            occasion.isNullOrBlank() || suggestion.occasion.equals(occasion, ignoreCase = true)
        }
}
