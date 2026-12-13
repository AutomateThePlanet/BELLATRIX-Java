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

package configuration;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import solutions.bellatrix.core.configuration.ConfigurationService;
import solutions.bellatrix.ios.configuration.IOSSettings;

public class IOSSettingsSampleTests {
    @Test
    public void devSampleSettingsFileMapsToIOSSettings() {
        assertSampleSettingsFileMapsToIOSSettings("dev");
    }

    @Test
    public void qaSampleSettingsFileMapsToIOSSettings() {
        assertSampleSettingsFileMapsToIOSSettings("qa");
    }

    private void assertSampleSettingsFileMapsToIOSSettings(String environment) {
        var json = ConfigurationService.getFileAsString(String.format("testFrameworkSettings.%s.json", environment));
        var section = JsonParser.parseString(json).getAsJsonObject().get(ConfigurationService.getSectionName(IOSSettings.class));

        Assertions.assertNotNull(section, "the sample settings file has no iOSSettings section");
        var settings = new Gson().fromJson(section, IOSSettings.class);
        Assertions.assertEquals("http://127.0.0.1:4722", settings.getServiceUrl());
        Assertions.assertEquals("11.3", settings.getDefaultIOSVersion());
        Assertions.assertEquals("iPhone 6", settings.getDefaultDeviceName());
        Assertions.assertEquals(Boolean.TRUE, settings.getDownloadDemoApps(), "the sample settings should download the demo apps");
        Assertions.assertEquals("${user.home}/TestApp.app.zip", settings.getDefaultAppPath(), "the sample app path should match where DownloadDemoAppsPlugin downloads");
    }
}
