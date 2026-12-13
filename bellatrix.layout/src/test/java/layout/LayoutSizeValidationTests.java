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

package layout;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LayoutSizeValidationTests {
    private final TestLayoutComponent component = new TestLayoutComponent("component", 0, 0, 120, 40);

    @Test
    public void widthValidationUsesComponentWidth() {
        Assertions.assertDoesNotThrow(() -> component.width().equal(120).validate());
        Assertions.assertThrows(AssertionError.class, () -> component.width().equal(40).validate());
    }

    @Test
    public void heightValidationUsesComponentHeight() {
        Assertions.assertDoesNotThrow(() -> component.height().equal(40).validate());
        Assertions.assertThrows(AssertionError.class, () -> component.height().equal(120).validate());
    }
}
