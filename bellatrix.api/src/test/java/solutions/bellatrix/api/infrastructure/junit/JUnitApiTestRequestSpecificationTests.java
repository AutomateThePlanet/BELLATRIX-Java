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

package solutions.bellatrix.api.infrastructure.junit;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseBuilder;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class JUnitApiTestRequestSpecificationTests {
    @Test
    public void givenRequestUsesBaseUriAndPathFromApiSettings() throws Exception {
        var spec = (FilterableRequestSpecification)new ProbeApiTest().initializeAndGivenRequest();

        Assertions.assertEquals("https://api.bellatrix.test", spec.getBaseUri());
        Assertions.assertEquals("/v1", spec.getBasePath());
        Assertions.assertEquals("bellatrix-unit-test", spec.getHeaders().getValue("X-Client"));
    }

    @Test
    public void unsetBaseUriAndPathAreNotApplied() throws Exception {
        var spec = (FilterableRequestSpecification)new NoBaseProbeApiTest().initializeAndGivenRequest();

        Assertions.assertEquals(RestAssured.DEFAULT_URI, spec.getBaseUri());
        Assertions.assertEquals(RestAssured.DEFAULT_PATH, spec.getBasePath());
    }

    @Test
    public void fullUrlInRequestWinsOverBaseUri() throws Exception {
        var requestedUri = new AtomicReference<String>();

        new ProbeApiTest().initializeAndGivenRequest()
                .filter((request, response, context) -> {
                    requestedUri.set(request.getURI());
                    return new ResponseBuilder().setStatusCode(200).setBody("").build();
                })
                .get("https://other.bellatrix.test/v2/items");

        Assertions.assertEquals("https://other.bellatrix.test/v2/items", requestedUri.get());
    }

    @Test
    public void missingHeadersSectionDoesNotThrow() {
        var builder = new RequestSpecBuilder();

        Assertions.assertDoesNotThrow(() -> ApiTest.addDefaultHeaders(builder, null));
        Assertions.assertNull(((FilterableRequestSpecification)builder.build()).getHeaders().get("X-Client"));
    }

    @Test
    public void emptyHeaderEntriesAreSkipped() {
        var header = new HashMap<String, String>();
        header.put("X-Client", "bellatrix-unit-test");
        var headers = new ArrayList<HashMap<String, String>>();
        headers.add(null);
        headers.add(header);
        var builder = new RequestSpecBuilder();

        ApiTest.addDefaultHeaders(builder, headers);

        Assertions.assertEquals("bellatrix-unit-test", ((FilterableRequestSpecification)builder.build()).getHeaders().getValue("X-Client"));
    }

    static class ProbeApiTest extends ApiTest {
        RequestSpecification initializeAndGivenRequest() throws Exception {
            beforeEach();
            return givenRequest();
        }
    }

    static class NoBaseProbeApiTest extends ProbeApiTest {
        @Override
        protected String getBaseUri() {
            return null;
        }

        @Override
        protected String getBasePath() {
            return " ";
        }
    }
}
