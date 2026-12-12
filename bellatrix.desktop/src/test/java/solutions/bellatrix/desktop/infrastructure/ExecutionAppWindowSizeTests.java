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

package solutions.bellatrix.desktop.infrastructure;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;

import static org.mockito.Mockito.*;

public class ExecutionAppWindowSizeTests {
    @ExecutionApp(appPath = "C:/Apps/Calculator.exe", width = 800, height = 600)
    static class SizedApp {
        @ExecutionApp(appPath = "C:/Apps/Calculator.exe", width = 1024, height = 768)
        public void sizedTest() {
        }
    }

    @Test
    public void classLevelExecutionAppWidthAndHeightReachAppConfiguration() {
        var configuration = new AppLifecyclePlugin().getExecutionAppClassLevel(SizedApp.class);

        Assertions.assertEquals(800, configuration.getWidth());
        Assertions.assertEquals(600, configuration.getHeight());
    }

    @Test
    public void methodLevelExecutionAppWidthAndHeightReachAppConfiguration() throws NoSuchMethodException {
        var configuration = new AppLifecyclePlugin().getExecutionAppMethodLevel(SizedApp.class.getMethod("sizedTest"));

        Assertions.assertEquals(1024, configuration.getWidth());
        Assertions.assertEquals(768, configuration.getHeight());
    }

    @Test
    public void changeWindowSizeSetsWidthAndHeightInOrder() {
        var driver = mock(WebDriver.class, RETURNS_DEEP_STUBS);
        var configuration = new AppLifecyclePlugin().getExecutionAppClassLevel(SizedApp.class);

        DriverService.changeWindowSize(driver, configuration);

        verify(driver.manage().window()).setSize(new Dimension(800, 600));
    }
}
