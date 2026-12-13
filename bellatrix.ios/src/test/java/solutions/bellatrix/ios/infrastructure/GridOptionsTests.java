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

package solutions.bellatrix.ios.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.ios.configuration.GridSettings;

import java.util.HashMap;
import java.util.List;

public class GridOptionsTests {
    private final AppConfiguration appConfiguration = new AppConfiguration(Lifecycle.RESTART_EVERY_TIME, "17.0", "iPhone 15", "/Users/test/TestApp.app.zip");

    @AfterEach
    public void clearCustomDriverOptions() {
        DriverService.getCustomDriverOptions().clear();
    }

    private static GridSettings gridSettings(String key, Object value) {
        var arguments = new HashMap<String, Object>();
        arguments.put(key, value);
        var gridSettings = new GridSettings();
        gridSettings.setProviderName("grid");
        gridSettings.setUrl("http://127.0.0.1:4444/wd/hub");
        gridSettings.setArguments(List.of(arguments));
        return gridSettings;
    }

    @Test
    public void gridArgumentsReachGridModeCapabilities() {
        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettings("build", "bellatrix_run"));

        Assertions.assertEquals("bellatrix_run", caps.getCapability("build"));
    }

    @Test
    public void customDriverOptionsOverrideGridArguments() {
        DriverService.addDriverOptions("build", "custom_run");

        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettings("build", "bellatrix_run"));

        Assertions.assertEquals("custom_run", caps.getCapability("build"));
    }

    @Test
    public void gridSettingsWithoutArgumentsAreAllowed() {
        Assertions.assertDoesNotThrow(() -> DriverService.createGridModeOptions(appConfiguration, new GridSettings()));
    }
}
