import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MainTest {
    @Test
    fun shouldParseEverySupportedAction() {
        assertEquals(Action.READ, Action.parse("read"))
        assertEquals(Action.WRITE, Action.parse("write"))
        assertEquals(Action.EXECUTE, Action.parse("execute"))
    }

    @Test
    fun shouldReturnNullForUnknownAction() {
        assertNull(Action.parse("delete"))
        assertNull(Action.parse(""))
    }

    @Test
    fun shouldHashPasswordUsingSaltAndSha256() {
        assertEquals(
            "e723c99012295153f1d2fc5f95e22a674900f0ce4c9f288253e4bcbcb7fe9c9a",
            hashPassword("qwerty", "s4lt_alice")
        )
    }

    @Test
    fun shouldProduceDifferentHashesForDifferentSalts() {
        assertNotEquals(hashPassword("password", "salt-one"), hashPassword("password", "salt-two"))
    }

    @Test
    fun shouldGrantInheritedReadPermissionToAlice() {
        assertTrue(hasAccess("alice", "A.B.C", Action.READ))
    }

    @Test
    fun shouldGrantExplicitExecutePermissionToAlice() {
        assertTrue(hasAccess("alice", "A.B.C", Action.EXECUTE))
    }

    @Test
    fun shouldGrantInheritedWritePermissionToAlice() {
        assertTrue(hasAccess("alice", "A.B.C", Action.WRITE))
    }

    @Test
    fun shouldGrantPermissionToBobOnNestedResource() {
        assertTrue(hasAccess("bob", "X.Y", Action.WRITE))
    }

    @Test
    fun shouldDenyPermissionForUnknownUser() {
        assertFalse(hasAccess("nobody", "A", Action.READ))
    }

    @Test
    fun shouldAcceptValidResourcePaths() {
        assertTrue(RESOURCE_REGEX.matches("A"))
        assertTrue(RESOURCE_REGEX.matches("A.B.C"))
        assertTrue(RESOURCE_REGEX.matches("resource_1.child2"))
    }

    @Test
    fun shouldRejectInvalidResourcePaths() {
        assertFalse(RESOURCE_REGEX.matches(""))
        assertFalse(RESOURCE_REGEX.matches(".A"))
        assertFalse(RESOURCE_REGEX.matches("A."))
        assertFalse(RESOURCE_REGEX.matches("A..B"))
        assertFalse(RESOURCE_REGEX.matches("A-B"))
        assertFalse(RESOURCE_REGEX.matches("A".repeat(21)))
    }

    @Test
    fun shouldReturnSuccessForValidRequest() {
        assertEquals(Code.OK, run(arrayOf(
            "--login", "alice", "--password", "qwerty", "--action", "read",
            "--resource", "A.B.C", "--volume", "10"
        )))
    }

    @Test
    fun shouldReturnWrongLoginForUnknownUser() {
        assertEquals(Code.WRONG_LOGIN, run(arrayOf(
            "--login", "nobody", "--password", "qwerty", "--action", "read",
            "--resource", "A", "--volume", "1"
        )))
    }

    @Test
    fun shouldReturnWrongPasswordForInvalidPassword() {
        assertEquals(Code.WRONG_PASSWORD, run(arrayOf(
            "--login", "alice", "--password", "wrong", "--action", "read",
            "--resource", "A", "--volume", "1"
        )))
    }

    @Test
    fun shouldReturnUnknownActionForUnsupportedAction() {
        assertEquals(Code.UNKNOWN_ACTION, run(arrayOf(
            "--login", "alice", "--password", "qwerty", "--action", "delete",
            "--resource", "A", "--volume", "1"
        )))
    }

    @Test
    fun shouldReturnBadFormatForNegativeVolume() {
        assertEquals(Code.BAD_FORMAT, run(arrayOf(
            "--login", "alice", "--password", "qwerty", "--action", "read",
            "--resource", "A", "--volume", "-1"
        )))
    }

    @Test
    fun shouldReturnNoResourceForUnknownResource() {
        assertEquals(Code.NO_RESOURCE, run(arrayOf(
            "--login", "alice", "--password", "qwerty", "--action", "read",
            "--resource", "A.Z", "--volume", "1"
        )))
    }

    @Test
    fun shouldReturnNoAccessWhenPermissionIsMissing() {
        assertEquals(Code.NO_ACCESS, run(arrayOf(
            "--login", "bob", "--password", "12345", "--action", "read",
            "--resource", "A.B", "--volume", "1"
        )))
    }

    @Test
    fun shouldReturnVolumeExceededWhenRequestedVolumeIsTooLarge() {
        assertEquals(Code.VOLUME_EXCEEDED, run(arrayOf(
            "--login", "alice", "--password", "qwerty", "--action", "read",
            "--resource", "A.B.C", "--volume", "21"
        )))
    }
}
