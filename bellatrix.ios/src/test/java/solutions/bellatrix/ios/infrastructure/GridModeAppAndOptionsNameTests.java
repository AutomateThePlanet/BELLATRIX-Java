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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.ios.configuration.GridSettings;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GridModeAppAndOptionsNameTests {
    private final AppConfiguration appConfiguration = new AppConfiguration(Lifecycle.RESTART_EVERY_TIME, "17.0", "iPhone 15", "/Users/test/TestApp.app.zip");

    @Test
    public void appIsSetInGridMode() {
        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettings("bstack:options", Map.of()));

        Assertions.assertEquals("/Users/test/TestApp.app.zip", caps.getApp().orElse(null));
    }

    @Test
    public void browserIsSetForMobileWebInGridMode() {
        var caps = DriverService.createGridModeOptions(new AppConfiguration(true), gridSettings("bstack:options", Map.of()));

        Assertions.assertEquals("Safari", caps.getBrowserName());
    }

    @Test
    public void gridArgumentsAreSentUnderOptionsName() {
        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettings("bstack:options", Map.of("userName", "my-user", "accessKey", "my-key")));

        var options = (Map<?, ?>)caps.getCapability("bstack:options");
        Assertions.assertNotNull(options, "no bstack:options capability");
        Assertions.assertEquals("my-user", options.get("userName"));
        Assertions.assertEquals("my-key", options.get("accessKey"));
        Assertions.assertNull(caps.getCapability("userName"));
    }

    @Test
    public void gridArgumentsStayTopLevelWithoutOptionsName() {
        var caps = DriverService.createGridModeOptions(appConfiguration, gridSettings(null, Map.of("userName", "my-user")));

        Assertions.assertEquals("my-user", caps.getCapability("userName"));
    }

    private static GridSettings gridSettings(String optionsName, Map<String, Object> arguments) {
        var gridSettings = new GridSettings();
        gridSettings.setProviderName("browserstack");
        gridSettings.setOptionsName(optionsName);
        gridSettings.setUrl("https://hub.example.test/wd/hub");
        gridSettings.setArguments(List.of(new HashMap<>(arguments)));
        return gridSettings;
    }
}
