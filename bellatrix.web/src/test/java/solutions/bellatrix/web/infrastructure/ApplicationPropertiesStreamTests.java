/*
 * Copyright 2026 Automate The Planet Ltd.
 * Author: Anton Angelov
 * Licensed under the Apache License, Version 2.0 (the "License");
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package solutions.bellatrix.web.infrastructure;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ApplicationPropertiesStreamTests {
    @Test
    public void propertiesStreamIsClosedAfterReading() {
        var input = new CloseTrackingInputStream("buildName=nightly");

        var properties = DriverService.readProperties(input);

        Assertions.assertEquals("nightly", properties.getProperty("buildName"));
        Assertions.assertTrue(input.closed, "the application.properties stream was left open");
    }

    @Test
    public void propertiesStreamIsClosedWhenReadingFails() {
        var input = new CloseTrackingInputStream("") {
            @Override
            public int read(byte[] b, int off, int len) {
                throw new RuntimeException(new IOException("broken stream"));
            }
        };

        Assertions.assertThrows(RuntimeException.class, () -> DriverService.readProperties(input));
        Assertions.assertTrue(input.closed, "the application.properties stream was left open");
    }

    @Test
    public void missingStreamReturnsNull() {
        Assertions.assertNull(DriverService.readProperties(null));
    }

    private static class CloseTrackingInputStream extends ByteArrayInputStream {
        boolean closed;

        CloseTrackingInputStream(String content) {
            super(content.getBytes(StandardCharsets.ISO_8859_1));
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
