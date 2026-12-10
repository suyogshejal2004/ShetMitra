package com.suyogshejal.shetmitra.core.database

/**
 * Defines a single schema upgrade step from [fromVersion] to [toVersion].
 */
interface SchemaMigration {
    val fromVersion: Int
    val toVersion: Int
    val statements: List<String>
}

data class SqlSchemaMigration(
    override val fromVersion: Int,
    override val toVersion: Int,
    override val statements: List<String>,
) : SchemaMigration

/**
 * Computes and validates an ordered migration path between schema versions.
 */
object MigrationPlanner {
    fun plan(
        fromVersion: Int,
        toVersion: Int,
        migrations: List<SchemaMigration>,
    ): List<SchemaMigration> {
        if (fromVersion >= toVersion) return emptyList()

        val ordered = mutableListOf<SchemaMigration>()
        var current = fromVersion
        val visited = mutableSetOf<Int>()

        while (current < toVersion) {
            check(visited.add(current)) {
                "Cyclic migration detected at version $current."
            }
            val next = migrations
                .filter { it.fromVersion == current && it.toVersion <= toVersion && it.toVersion > current }
                .maxByOrNull { it.toVersion }
                ?: error("Missing database migration path from version $current to $toVersion.")
            ordered += next
            current = next.toVersion
        }
        return ordered
    }
}
