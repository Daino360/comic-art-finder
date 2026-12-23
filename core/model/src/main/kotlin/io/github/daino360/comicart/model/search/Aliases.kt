package io.github.daino360.comicart.model.search

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
enum class NameKind { ARTIST, CHARACTER, COMIC }

/** One person, character or comic and all the names it is known by (pen names, translations, spellings). */
@Serializable
data class AliasGroup(val canonical: String, val kind: NameKind, val variants: List<String> = emptyList()) {
    val allNames: List<String> get() = listOf(canonical) + variants
}

class AliasDictionary(val groups: List<AliasGroup>) {
    /** normalised name -> groups containing it */
    private val byName: Map<String, List<AliasGroup>> = buildMap<String, MutableList<AliasGroup>> {
        groups.forEach { g -> g.allNames.map(Text::normalize).distinct().forEach { getOrPut(it) { mutableListOf() }.add(g) } }
    }

    /** For each group, the words of each of its names (normalised). */
    private val nameWords: List<Pair<AliasGroup, List<Set<String>>>> =
        groups.map { g -> g to g.allNames.map { Text.tokens(it).toSet() } }

    /** Groups whose name equals the normalised query exactly. */
    fun exact(normalizedQuery: String): List<AliasGroup> = byName[normalizedQuery].orEmpty()

    /**
     * Groups with a name that contains every word of the query: "giraud" finds Moebius (Jean Giraud),
     * "mouse" finds Mickey Mouse. Needs at least one word of 4+ letters, so "man" or "the" match nothing.
     */
    fun containing(normalizedQuery: String): List<AliasGroup> {
        val words = normalizedQuery.split(' ').filter { it.isNotEmpty() }
        if (words.none { it.length >= 4 }) return emptyList()
        return nameWords.filter { (_, names) -> names.any { name -> words.all { it in name } } }.map { it.first }
    }

    /**
     * Groups whose name sounds or is spelt almost like the query: the whole name is similar
     * ("mobius" ~ "moebius"), or every word of the query is similar to a word of the group's names
     * ("girod" ~ "giraud").
     */
    fun close(normalizedQuery: String): List<AliasGroup> {
        val words = normalizedQuery.split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        val whole = byName.entries.filter { (name, _) -> Fuzzy.isSimilar(normalizedQuery, name) }.flatMap { it.value }
        val partial = if (words.none { it.length >= 4 }) emptyList() else {
            nameWords.filter { (_, names) ->
                val vocabulary = names.flatten()
                words.all { w -> vocabulary.any { it == w || Fuzzy.isSimilar(w, it) } }
            }.map { it.first }
        }
        return (whole + partial).distinct()
    }

    fun allNames(): Set<String> = byName.keys

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String) = AliasDictionary(json.decodeFromString(ListSerializer(AliasGroup.serializer()), text))

        /** The dictionary bundled with the app (core/model/src/main/resources/aliases.json). */
        fun bundled(): AliasDictionary {
            val stream = AliasDictionary::class.java.getResourceAsStream("/aliases.json")
                ?: return AliasDictionary(emptyList())
            return parse(stream.bufferedReader().use { it.readText() })
        }
    }
}
