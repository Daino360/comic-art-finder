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

    /** Groups whose name equals the normalised query exactly. */
    fun exact(normalizedQuery: String): List<AliasGroup> = byName[normalizedQuery].orEmpty()

    /** Groups whose name is within typo distance of the normalised query (whole-name comparison). */
    fun close(normalizedQuery: String): List<AliasGroup> =
        byName.entries.filter { (name, _) -> Fuzzy.isClose(normalizedQuery, name) }.flatMap { it.value }.distinct()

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
