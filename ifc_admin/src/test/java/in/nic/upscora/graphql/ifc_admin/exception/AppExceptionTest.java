package in.nic.upscora.graphql.ifc_admin.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AppExceptionTest {

    @Test
    void testAppExceptionWithMessage() {
        String errMsg = "Validation failed for vacancy details";
        AppException ex = new AppException(errMsg);
        assertNotNull(ex);
        assertEquals(errMsg, ex.getMessage());
    }

    @Test
    void testAppExceptionWithCause() {
        RuntimeException cause = new RuntimeException("Database timeout");
        AppException ex = new AppException("Internal error occurred", cause);
        assertNotNull(ex);
        assertEquals(cause, ex.getCause());
    }
}
