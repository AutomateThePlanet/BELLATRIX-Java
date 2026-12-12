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

public class LayoutAlignmentValidationTests {
    private final TestLayoutComponent base = new TestLayoutComponent("base", 10, 10, 100, 20);
    // same left edge, width and therefore centre and right edge as base, placed below it
    private final TestLayoutComponent verticallyAligned = new TestLayoutComponent("verticallyAligned", 10, 50, 100, 20);
    // different left edge, centre and right edge
    private final TestLayoutComponent verticallyMisaligned = new TestLayoutComponent("verticallyMisaligned", 30, 50, 70, 20);
    // same top edge, height and therefore centre and bottom edge as base, placed right of it
    private final TestLayoutComponent horizontallyAligned = new TestLayoutComponent("horizontallyAligned", 200, 10, 50, 20);
    // different top edge, centre and bottom edge
    private final TestLayoutComponent horizontallyMisaligned = new TestLayoutComponent("horizontallyMisaligned", 200, 40, 50, 30);

    @Test
    public void alignedVerticallyChecksPassForAlignedComponents() {
        Assertions.assertDoesNotThrow(() -> base.alignedVerticallyLeft(verticallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedVerticallyRight(verticallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedVerticallyCentered(verticallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedVerticallyAll(verticallyAligned).validate());
    }

    @Test
    public void alignedVerticallyChecksFailForMisalignedComponents() {
        Assertions.assertThrows(AssertionError.class, () -> base.alignedVerticallyLeft(verticallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedVerticallyRight(verticallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedVerticallyCentered(verticallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedVerticallyAll(verticallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedVerticallyLeft(verticallyAligned, verticallyMisaligned).validate());
    }

    @Test
    public void alignedHorizontallyChecksPassForAlignedComponents() {
        Assertions.assertDoesNotThrow(() -> base.alignedHorizontallyTop(horizontallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedHorizontallyBottom(horizontallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedHorizontallyCentered(horizontallyAligned).validate());
        Assertions.assertDoesNotThrow(() -> base.alignedHorizontallyAll(horizontallyAligned).validate());
    }

    @Test
    public void alignedHorizontallyChecksFailForMisalignedComponents() {
        Assertions.assertThrows(AssertionError.class, () -> base.alignedHorizontallyTop(horizontallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedHorizontallyBottom(horizontallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedHorizontallyCentered(horizontallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedHorizontallyAll(horizontallyMisaligned).validate());
        Assertions.assertThrows(AssertionError.class, () -> base.alignedHorizontallyTop(horizontallyAligned, horizontallyMisaligned).validate());
    }
}
