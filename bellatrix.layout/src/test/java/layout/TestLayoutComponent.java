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

import java.awt.*;

class TestLayoutComponent extends LayoutComponentValidationsBuilder {
    private final String name;
    private final Point location;
    private final Dimension size;

    TestLayoutComponent(String name, int x, int y, int width, int height) {
        this.name = name;
        this.location = new Point(x, y);
        this.size = new Dimension(width, height);
    }

    @Override
    public String getComponentName() {
        return name;
    }

    @Override
    public Point getLocation() {
        return location;
    }

    @Override
    public Dimension getSize() {
        return size;
    }
}
