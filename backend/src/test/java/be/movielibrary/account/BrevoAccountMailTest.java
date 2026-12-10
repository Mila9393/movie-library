package be.movielibrary.account;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BrevoAccountMailTest {
    @Test
    void submitsOneTransactionalMessageWithTrackingDeclined() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var mail = new BrevoAccountMail(builder, "test-key");

        server.expect(requestTo("https://api.brevo.com/v3/smtp/email"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("api-key", "test-key"))
            .andExpect(jsonPath("$.sender.email").value("owner@example.test"))
            .andExpect(jsonPath("$.sender.name").value("Movie Library"))
            .andExpect(jsonPath("$.replyTo.email").value("owner@example.test"))
            .andExpect(jsonPath("$.to.length()").value(1))
            .andExpect(jsonPath("$.to[0].email").value("member@example.test"))
            .andExpect(jsonPath("$.to[0].contactPixelTrackingConsent").value(false))
            .andExpect(jsonPath("$.subject").value("Invitation"))
            .andExpect(jsonPath("$.textContent").value("Your one-time link"))
            .andRespond(withSuccess());

        assertTrue(mail.available());
        mail.send("owner@example.test", "member@example.test", "Invitation", "Your one-time link");
        server.verify();
    }

    @Test
    void anEmptyKeyLeavesTheTransportDisabled() {
        assertFalse(new BrevoAccountMail("").available());
    }
}
