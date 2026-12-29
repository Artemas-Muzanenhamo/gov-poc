package com.gov.zw.client.identity;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.DslPart;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import au.com.dius.pact.core.model.annotations.PactDirectory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "IdentityService")
@MockServerConfig(port = "9999")
@PactDirectory("../pacts")
class IdentityClientTest {
    private static final String IDENTITIES_REFERENCE_PATH = "/identities/reference";
    private static final String ID = "1";
    private static final String IDENTITY_REF = "MUZAN1234";
    private static final String NAME = "Artemas";
    private static final String SURNAME = "Muzanenhamo";
    private static final String BIRTH_DATE = "21/01/1990";
    private static final String VILLAGE_OF_ORIGIN = "Mashayamombe";
    private static final String PLACE_OF_BIRTH = "Harare";
    private static final String DATE_OF_ISSUE = "22/01/2018";

    @Pact(provider = "identity-service", consumer = "health-service")
    public RequestResponsePact retrievePatientIdentityPact(PactDslWithProvider builder) {

        // Set Headers
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", APPLICATION_JSON_VALUE);

        // build the request/response
        return builder
                .given("identity details from the Health Service client")
                    .uponReceiving("a request from the Health-Service consumer")
                    .path(IDENTITIES_REFERENCE_PATH)
                    .method(HttpMethod.POST.name())
                    .body(idReferenceJson().toString(), APPLICATION_JSON_VALUE)
                .willRespondWith()
                    .status(HttpStatus.OK.value())
                    .headers(headers)
                    .body(identityJson())
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "retrievePatientIdentityPact")
    void verifyPatientIdentityPact(MockServer mockServer) {
        Identity identity =
                given()
                    .body(idReferenceJson().toString())
                    .accept(APPLICATION_JSON_VALUE)
                    .contentType(APPLICATION_JSON_VALUE)
                .then()
                    .request()
                    .post(mockServer.getUrl() + IDENTITIES_REFERENCE_PATH).as(Identity.class);

        Identity expectedIdentity =
                new Identity(ID, IDENTITY_REF, NAME, SURNAME,
                        BIRTH_DATE, VILLAGE_OF_ORIGIN,
                        PLACE_OF_BIRTH, DATE_OF_ISSUE);
        assertThat(identity.id()).isEqualTo(expectedIdentity.id());
        assertThat(identity.identityRef()).isEqualTo(expectedIdentity.identityRef());
        assertThat(identity.name()).isEqualTo(expectedIdentity.name());
        assertThat(identity.surname()).isEqualTo(expectedIdentity.surname());
        assertThat(identity.birthDate()).isEqualTo(expectedIdentity.birthDate());
        assertThat(identity.villageOfOrigin()).isEqualTo(expectedIdentity.villageOfOrigin());
        assertThat(identity.placeOfBirth()).isEqualTo(expectedIdentity.placeOfBirth());
        assertThat(identity.dateOfIssue()).isEqualTo(expectedIdentity.dateOfIssue());
        assertThat(identity).isEqualTo(expectedIdentity).hasSameHashCodeAs(expectedIdentity);
    }

    // What I will send as a Request in the Pact JSON
    private DslPart idReferenceJson() {
        return new PactDslJsonBody()
                .stringType("idRef", "MUZAN1234")
                .stringType("id-name", "Artemas")
                .stringType("id-surname", "Muzanenhamo");
    }

    // What I will get as a Response in the Pact JSON
    private DslPart identityJson() {
        return new PactDslJsonBody()
                .stringType("id", ID)
                .stringType("identityRef", IDENTITY_REF)
                .stringType("name", NAME)
                .stringType("surname", SURNAME)
                .stringType("birthDate", BIRTH_DATE)
                .stringType("villageOfOrigin", VILLAGE_OF_ORIGIN)
                .stringType("placeOfBirth", PLACE_OF_BIRTH)
                .stringType("dateOfIssue", DATE_OF_ISSUE);
    }
}
