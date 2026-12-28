package com.noop.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.sql.DriverManager

class BackupMergePolicyTest {
    @Test
    fun allRoomTablesAndUniqueKeysAreExplicit() {
        val schema = JSONObject(checkNotNull(javaClass.getResourceAsStream("/schema_oracle.json"))
            .bufferedReader().use { it.readText() }).getJSONObject("tables")
        val android = schema.keys().asSequence()
            .filter { schema.getJSONObject(it).getString("platform") != "ios_only" }.toSet()
        val tables = BackupMergePolicy.tables
        assertEquals(android, tables.map { it.name }.toSet())
        assertEquals(android.size, tables.size)
        for (table in tables) {
            val entity = schema.getJSONObject(table.name)
            val pk = entity.getJSONArray("primaryKey")
            assertEquals(table.name, (0 until pk.length()).map { pk.getString(it) }, table.primary)
            val indices = entity.getJSONArray("indices")
            val unique = (0 until indices.length()).map { indices.getJSONObject(it) }
                .filter { it.optBoolean("unique") }.map { index ->
                    val columns = index.getJSONArray("columns")
                    (0 until columns.length()).map { columns.getString(it) }
                }
            assertEquals(table.name, if (table.alternate.isEmpty()) emptyList<List<String>>() else listOf(table.alternate), unique)
        }
    }

    @Test
    fun classifiesNewDuplicateAndConflictWithoutMutatingCurrent() {
        val a = mapOf("id" to "first", "signal" to byteArrayOf(1, 2), "reading" to null)
        val equal = mapOf("id" to "first", "signal" to byteArrayOf(1, 2), "reading" to null)
        val changed = equal + ("reading" to 0L)
        assertEquals(BackupMergePolicy.Decision.NEW, BackupMergePolicy.classify(a, emptyList()))
        assertEquals(BackupMergePolicy.Decision.DUPLICATE, BackupMergePolicy.classify(a, listOf(equal)))
        assertEquals(BackupMergePolicy.Decision.CONFLICT, BackupMergePolicy.classify(a, listOf(changed)))
        assertEquals(BackupMergePolicy.Decision.CONFLICT, BackupMergePolicy.classify(a, listOf(equal, changed)))
    }

    @Test
    fun secondaryIdentityFindsCollisionEvenWhenSurrogateIdDiffers() {
        val table = BackupMergePolicy.tables.single { it.name == "liftExercise" }
        val incoming = mapOf("id" to "old-id", "deviceId" to "strap", "name" to "Squat")
        val lookup = BackupMergePolicy.identityLookup(table, incoming)
        DriverManager.getConnection("jdbc:sqlite::memory:").use { db ->
            db.createStatement().use { stmt ->
                stmt.execute("CREATE TABLE liftExercise (id TEXT PRIMARY KEY, deviceId TEXT NOT NULL, name TEXT NOT NULL, UNIQUE(deviceId,name))")
                stmt.execute("INSERT INTO liftExercise VALUES ('new-id','strap','Squat')")
            }
            db.prepareStatement(lookup.sql).use { stmt ->
                lookup.args.forEachIndexed { i, arg -> stmt.setObject(i+1,arg) }
                stmt.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    val current = mapOf("id" to rows.getString("id"), "deviceId" to rows.getString("deviceId"), "name" to rows.getString("name"))
                    assertEquals(BackupMergePolicy.Decision.CONFLICT, BackupMergePolicy.classify(incoming, listOf(current)))
                }
            }
        }
    }

    @Test
    fun incompleteIdentityFailsClosed() {
        val table = BackupMergePolicy.tables.single { it.name == "rrInterval" }
        try {
            BackupMergePolicy.identityLookup(table, mapOf("deviceId" to "strap", "ts" to 1L, "rrMs" to 850L))
            fail("Missing sequence must not collapse distinct RR intervals")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }
}
