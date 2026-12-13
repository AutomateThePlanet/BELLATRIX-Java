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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.desktop.configuration.GridSettings;

import java.util.concurrent.CompletableFuture;

public class CustomDriverOptionsTests {
    private final AppConfiguration appConfiguration = new AppConfiguration(Lifecycle.RESTART_EVERY_TIME, "C:/Apps/Calculator.exe");

    @AfterEach
    public void clearCustomDriverOptions() {
        DriverService.getCustomDriverOptions().clear();
    }

    @Test
    public void customDriverOptionsReachRegularModeCapabilities() {
        DriverService.addDriverOptions("appArguments", "MyTestFile.txt");

        var caps = DriverService.createRegularModeOptions(appConfiguration);

        Assertions.assertEquals("MyTestFile.txt", caps.getCapability("appArguments"));
    }

    @Test
    public void customDriverOptionsReachGridModeCapabilities() {
        DriverService.addDriverOptions("appArguments", "MyTestFile.txt");

        var caps = DriverService.createGridModeOptions(appConfiguration, new GridSettings());

        Assertions.assertEquals("MyTestFile.txt", caps.getCapability("appArguments"));
    }

    @Test
    public void customDriverOptionsOverrideDefaultCapabilities() {
        DriverService.addDriverOptions("appWorkingDir", "C:\\MyTestFolder\\");

        var caps = DriverService.createRegularModeOptions(appConfiguration);

        Assertions.assertEquals("C:\\MyTestFolder\\", caps.getCapability("appWorkingDir"));
    }

    @Test
    public void customDriverOptionsSurviveAppRestart() {
        // configure() runs once per thread, before the first app start; RESTART_EVERY_TIME closes and starts the app again.
        DriverService.addDriverOptions("appArguments", "MyTestFile.txt");
        DriverService.close();

        var caps = DriverService.createRegularModeOptions(appConfiguration);

        Assertions.assertEquals("MyTestFile.txt", caps.getCapability("appArguments"));
    }

    @Test
    public void customDriverOptionsCanBeAddedFromAnotherThread() {
        var added = CompletableFuture.runAsync(() -> DriverService.addDriverOptions("appArguments", "MyTestFile.txt"));

        Assertions.assertDoesNotThrow(() -> added.get());
    }
}
