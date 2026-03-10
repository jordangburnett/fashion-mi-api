package com.oriongrey.fashionmiapi.graphql

data class OutfitSuggestion(
    val id: String,
    val title: String,
    val occasion: String,
    val palette: List<String>,
    val layers: List<String>,
)
