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

package solutions.bellatrix.api.infrastructure.testng;

import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestNgApiTestRequestSpecificationTests {
    @Test
    public void givenRequestReturnsSpecificationBuiltFromApiSettings() throws Exception {
        var spec = (FilterableRequestSpecification)new ProbeApiTest().initializeAndGivenRequest();

        Assertions.assertEquals("https://api.bellatrix.test", spec.getBaseUri());
        Assertions.assertEquals("/v1", spec.getBasePath());
        Assertions.assertEquals("bellatrix-unit-test", spec.getHeaders().getValue("X-Client"));
        Assertions.assertTrue(spec.getContentType().startsWith("application/json"), spec.getContentType());
    }

    static class ProbeApiTest extends ApiTest {
        RequestSpecification initializeAndGivenRequest() throws Exception {
            beforeEach();
            return givenRequest();
        }
    }
}
